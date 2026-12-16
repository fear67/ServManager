import argparse
import os
import platform
import subprocess
import time
from datetime import datetime, timezone

import psutil
import requests

# Конфигурация Supabase
SUPABASE_URL = "https://zoxldqjdavoznjkfeqmx.supabase.co"
SUPABASE_ANON_KEY = "sb_publishable_rJCNPe3VpOOLy9_cnm87PQ_euys3Kj2"
SERVERS_TABLE = "Server_list"

# Текущая рабочая директория агента
current_cwd = os.getcwd()
last_incident_closed_at = 0.0
INCIDENT_COOLDOWN_SEC = 300


def get_headers(server_token: str) -> dict:
    return {
        "apikey": SUPABASE_ANON_KEY,
        "Authorization": f"Bearer {SUPABASE_ANON_KEY}",
        "Content-Type": "application/json",
        "Prefer": "return=minimal",
        "x-server-token": server_token,
    }


def iso_now() -> str:
    return datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")


def decode_console_bytes(data: bytes | None) -> str:
    if not data:
        return ""
    if platform.system() == "Windows":
        for enc in ("utf-8", "cp866", "cp1251"):
            try:
                return data.decode(enc)
            except UnicodeDecodeError:
                continue
        return data.decode("cp866", errors="replace")
    return data.decode("utf-8", errors="replace")


def detect_os_pretty_name() -> str:
    if platform.system() == "Windows":
        return f"Windows {platform.release()}"
    try:
        if os.path.isfile("/etc/os-release"):
            with open("/etc/os-release", "r", encoding="utf-8") as f:
                for line in f:
                    if line.startswith("PRETTY_NAME="):
                        return line.split("=", 1)[1].strip().strip('"')
    except Exception:
        pass
    return f"{platform.system()} {platform.release()}"


def sync_host_metadata(server_id: str, server_token: str):
    """При старте обновляет название дистрибутива ОС в БД, если оно не задано."""
    headers = get_headers(server_token)
    try:
        r = requests.get(
            f"{SUPABASE_URL}/rest/v1/{SERVERS_TABLE}?id=eq.{server_id}&select=OC",
            headers=headers,
            timeout=10,
        )
        rows = r.json() if r.ok else []
        if rows and rows[0].get("OC") in (None, "", "Linux", "Windows"):
            os_name = detect_os_pretty_name()
            requests.patch(
                f"{SUPABASE_URL}/rest/v1/{SERVERS_TABLE}?id=eq.{server_id}",
                headers=headers,
                json={"OC": os_name},
                timeout=10,
            )
    except Exception as e:
        print(f"[Host Metadata Warning] {e}")


def collect_and_send_telemetry(server_id: str, server_token: str):
    headers = get_headers(server_token)

    cpu_pct = int(round(psutil.cpu_percent(interval=0.5)))
    ram_pct = int(round(psutil.virtual_memory().percent))

    disk_path = "C:\\" if platform.system() == "Windows" else "/"
    disk = psutil.disk_usage(disk_path)
    disk_used_gb = int(round(disk.used / (1024 ** 3)))
    disk_pct = int(round(disk.percent))
    uptime_sec = int(time.time() - psutil.boot_time())

    log_payload = {
        "datetime": iso_now(),
        "Server": server_id,
        "CPU_usage": cpu_pct,
        "RAM_usage": ram_pct,
        "UPtime": uptime_sec,
        "Disk_usage": disk_used_gb,
        "Disk_usage_percantage": disk_pct,
    }
    r_log = requests.post(
        f"{SUPABASE_URL}/rest/v1/Server_logs",
        headers=headers,
        json=log_payload,
        timeout=10,
    )
    if not r_log.ok:
        print(f"[Telemetry Error] {r_log.status_code}: {r_log.text}")

    status = "Online"
    try:
        r_params = requests.get(
            f"{SUPABASE_URL}/rest/v1/Parameters?id=eq.{server_id}",
            headers=headers,
            timeout=10,
        )
        params_list = r_params.json() if r_params.ok else []
        if params_list:
            p = params_list[0]
            if not p.get("maintenance_mode", False):
                cpu_thr = p.get("CPU_threshold", 90)
                ram_thr = p.get("RAM_threshold", 90)
                disk_thr = p.get("disk_threshold", 90)

                is_exceeded = (
                    cpu_pct >= cpu_thr
                    or ram_pct >= ram_thr
                    or disk_pct >= disk_thr
                )
                is_recovered = (
                    cpu_pct < max(0, cpu_thr - 5)
                    and ram_pct < max(0, ram_thr - 5)
                    and disk_pct < max(0, disk_thr - 5)
                )

                if is_exceeded:
                    status = "Alert"
                    handle_incident_open(
                        server_id, cpu_pct, cpu_thr, ram_pct, ram_thr, disk_pct, disk_thr, headers
                    )
                elif is_recovered:
                    handle_incident_close(server_id, headers)
                else:
                    if has_active_incident(server_id, headers):
                        status = "Alert"
    except Exception as e:
        print(f"[Params Warning] {e}")

    r_srv = requests.patch(
        f"{SUPABASE_URL}/rest/v1/{SERVERS_TABLE}?id=eq.{server_id}",
        headers=headers,
        json={"Status": status},
        timeout=10,
    )
    if not r_srv.ok:
        print(f"[Status Error] {r_srv.status_code}: {r_srv.text}")
    else:
        print(
            f"[{iso_now()}] OK | CPU: {cpu_pct}% | RAM: {ram_pct}% | Disk: {disk_pct}% | Status: {status}"
        )


def has_active_incident(server_id: str, headers: dict) -> bool:
    r = requests.get(
        f"{SUPABASE_URL}/rest/v1/Event_list?server=eq.{server_id}&status=eq.active&select=id",
        headers=headers,
        timeout=10,
    )
    if not r.ok:
        print(f"[Incident Check Error] {r.status_code}: {r.text}")
        return False
    return len(r.json()) > 0


def handle_incident_open(
    server_id: str,
    cpu: int,
    cpu_thr: int,
    ram: int,
    ram_thr: int,
    disk: int,
    disk_thr: int,
    headers: dict,
):
    global last_incident_closed_at
    if has_active_incident(server_id, headers):
        return

    if time.time() - last_incident_closed_at < INCIDENT_COOLDOWN_SEC:
        return

    reasons = []
    if cpu >= cpu_thr:
        reasons.append(f"CPU {cpu}% >= {cpu_thr}%")
    if ram >= ram_thr:
        reasons.append(f"RAM {ram}% >= {ram_thr}%")
    if disk >= disk_thr:
        reasons.append(f"Disk {disk}% >= {disk_thr}%")
    incident_title = "Threshold exceeded: " + ", ".join(reasons)

    r_post = requests.post(
        f"{SUPABASE_URL}/rest/v1/Event_list",
        headers=headers,
        json={
            "datetime_start": iso_now(),
            "server": server_id,
            "type": "critical",
            "status": "active",
        },
        timeout=10,
    )
    if r_post.ok:
        print(f"[Incident OPEN] {incident_title}")
    else:
        print(f"[Incident OPEN Error] {r_post.status_code}: {r_post.text}")


def handle_incident_close(server_id: str, headers: dict):
    global last_incident_closed_at
    if not has_active_incident(server_id, headers):
        return

    r = requests.patch(
        f"{SUPABASE_URL}/rest/v1/Event_list?server=eq.{server_id}&status=eq.active",
        headers=headers,
        json={
            "status": "resolved",
            "datetime_end": iso_now(),
        },
        timeout=10,
    )
    if r.ok:
        last_incident_closed_at = time.time()
        print("[Incident RESOLVED] All metrics back to normal.")
    else:
        print(f"[Incident CLOSE Error] {r.status_code}: {r.text}")


def execute_shell_command(command_text: str) -> tuple[str, str]:
    global current_cwd
    cmd = command_text.strip()
    is_win = platform.system() == "Windows"

    # 1. Обработка смены директории (cd и смена диска на Windows)
    if (
        cmd == "cd"
        or cmd.startswith("cd ")
        or cmd.startswith("cd\t")
        or (is_win and len(cmd) == 2 and cmd[1] == ":" and cmd[0].isalpha())
    ):
        if len(cmd) == 2 and cmd[1] == ":":
            target = cmd.upper() + "\\"
        else:
            target = cmd[2:].strip()
            if is_win and target.lower().startswith("/d"):
                target = target[2:].strip()
            if (target.startswith('"') and target.endswith('"')) or (
                target.startswith("'") and target.endswith("'")
            ):
                target = target[1:-1]
            if is_win and len(target) == 2 and target[1] == ":" and target[0].isalpha():
                target = target + "\\"

        if not target:
            return f"Current directory: {current_cwd}", "Success"

        expanded_target = os.path.expanduser(os.path.expandvars(target))
        new_path = os.path.normpath(os.path.join(current_cwd, expanded_target))

        if os.path.isdir(new_path):
            current_cwd = new_path
            return f"Changed directory to: {current_cwd}", "Success"
        return f"Directory not found: {new_path}", "Failed"

    # 2. Фоновый запуск долгих процессов через префикс "bg "
    if cmd.lower().startswith("bg "):
        bg_cmd = cmd[3:].strip()
        try:
            if is_win:
                proc = subprocess.Popen(
                    bg_cmd,
                    shell=True,
                    cwd=current_cwd,
                    stdout=subprocess.DEVNULL,
                    stderr=subprocess.DEVNULL,
                    stdin=subprocess.DEVNULL,
                    creationflags=subprocess.DETACHED_PROCESS | subprocess.CREATE_NEW_PROCESS_GROUP,
                )
            else:
                proc = subprocess.Popen(
                    bg_cmd,
                    shell=True,
                    cwd=current_cwd,
                    stdout=subprocess.DEVNULL,
                    stderr=subprocess.DEVNULL,
                    stdin=subprocess.DEVNULL,
                    start_new_session=True,
                )
            return f"Started in background (PID: {proc.pid})", "Success"
        except Exception as e:
            return f"Background start error: {e}", "Failed"


# 3. Обычные команды с stdin=DEVNULL (чтобы интерактивные запросы пароля не вешали агент)
    try:
        proc = subprocess.run(
            cmd,
            shell=True,
            cwd=current_cwd,
            capture_output=True,
            stdin=subprocess.DEVNULL,
            timeout=30,
        )
        stdout_str = decode_console_bytes(proc.stdout)
        stderr_str = decode_console_bytes(proc.stderr)
        output = (stdout_str + stderr_str).strip()
        output = output or f"(Exit code {proc.returncode})"
        final_status = "Success" if proc.returncode == 0 else "Failed"
        return output, final_status

    except subprocess.TimeoutExpired:
        return "Error: Command timed out after 30s", "Failed"
    except Exception as e:
        return f"Execution error: {e}", "Failed"


def prepare_linux_power_command(command_text: str) -> str:
    """Адаптирует команду питания на Linux под права текущего пользователя и графическую сессию."""
    if platform.system() == "Windows":
        return command_text
    is_root = hasattr(os, "geteuid") and os.geteuid() == 0
    prefix = "" if is_root else "sudo -n "
    cmd = command_text.strip().lower()

    if "reboot" in cmd or "init 6" in cmd:
        return f"{prefix}systemctl reboot -i"
    if "shutdown" in cmd or "poweroff" in cmd or "halt" in cmd or "init 0" in cmd:
        return f"{prefix}systemctl poweroff -i"
    return command_text


def poll_and_execute_commands(server_id: str, server_token: str):
    headers = get_headers(server_token)
    r = requests.get(
        f"{SUPABASE_URL}/rest/v1/Commands_queue?server=eq.{server_id}&status=eq.In_queue&order=id.asc",
        headers=headers,
        timeout=10,
    )
    if not r.ok:
        print(f"[Poll Error] {r.status_code}: {r.text}")
        return

    for cmd_obj in r.json():
        cmd_id = cmd_obj["id"]
        command_text = cmd_obj["command"].strip()
        print(f"[CMD #{cmd_id}] ({current_cwd}) Executing: {command_text}")

        cmd_lower = command_text.lower()
        is_power_cmd = any(
            kw in cmd_lower
            for kw in ("shutdown", "reboot", "poweroff", "halt", "init 0", "init 6")
        )

        # Команды выключения/перезагрузки: сначала фиксируем Success и Offline в БД
        if is_power_cmd:
            final_power_cmd = prepare_linux_power_command(command_text)
            requests.patch(
                f"{SUPABASE_URL}/rest/v1/Commands_queue?id=eq.{cmd_id}",
                headers=headers,
                json={
                    "status": "Success",
                    "datetime_execution": iso_now(),
                    "server_output": f"[{current_cwd}]\nPower command accepted. Executing: {final_power_cmd}",
                },
                timeout=10,
            )
            requests.patch(
                f"{SUPABASE_URL}/rest/v1/{SERVERS_TABLE}?id=eq.{server_id}",
                headers=headers,
                json={"Status": "Offline"},
                timeout=10,
            )
            print(f"[CMD #{cmd_id}] Power command confirmed in DB. Executing: {final_power_cmd}")
            time.sleep(1.5)
            subprocess.Popen(final_power_cmd, shell=True, stdin=subprocess.DEVNULL)
            continue

        requests.patch(
            f"{SUPABASE_URL}/rest/v1/Commands_queue?id=eq.{cmd_id}",
            headers=headers,
            json={"status": "Processing"},
            timeout=10,
        )

        output, final_status = execute_shell_command(command_text)

        r_upd = requests.patch(
            f"{SUPABASE_URL}/rest/v1/Commands_queue?id=eq.{cmd_id}",
            headers=headers,
            json={
                "status": final_status,
                "datetime_execution": iso_now(),
                "server_output": f"[{current_cwd}]\n{output}"[:4000],
            },
            timeout=10,
        )
        if not r_upd.ok:
            print(f"[CMD #{cmd_id} Update Error] {r_upd.status_code}: {r_upd.text}")
        else:
            print(f"[CMD #{cmd_id}] Done ({final_status}) -> CWD: {current_cwd}")


def main():
    parser = argparse.ArgumentParser(description="ServManager Agent")
    parser.add_argument("--id", required=True, help="Server UUID")
    parser.add_argument("--token", required=True, help="Server Token UUID")
    args = parser.parse_args()

    print(f"Starting ServManager Agent ({detect_os_pretty_name()}) for server {args.id}...")
    print(f"Initial directory: {current_cwd}")
    sync_host_metadata(args.id, args.token)
    last_telemetry = 0.0

    while True:
        try:
            now = time.time()
            if now - last_telemetry >= 15.0:
                collect_and_send_telemetry(args.id, args.token)
                last_telemetry = now

            poll_and_execute_commands(args.id, args.token)
        except Exception as e:
            print(f"[Loop Error] {e}")

        time.sleep(2.0)


if __name__ == "__main__":
    main()
