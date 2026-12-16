package com.example.servmanager.presentation.utils

object AgentInstallGuide {

    // Замените <USER>/<REPO> на ваш логин и имя репозитория на GitHub
    private const val AGENT_RAW_URL =
        "https://github.com/fear67/ServManager/blob/master/python_user_agent/ServManager_agent.py"

    fun buildCommand(serverId: String, token: String, osType: String?): String {
        val isWin = osType.equals("Windows", ignoreCase = true)
        return if (isWin) {
            """
            mkdir C:\ServManager
            cd /d C:\ServManager
            curl -L "$AGENT_RAW_URL" -o servmanager_agent.py
            pip install requests psutil
            python servmanager_agent.py --id $serverId --token $token
            """.trimIndent()
        } else {
            """
            mkdir -p ~/servmanager && cd ~/servmanager
            curl -fsSL "$AGENT_RAW_URL" -o servmanager_agent.py
            python3 -m venv venv
            ./venv/bin/pip install requests psutil
            nohup ./venv/bin/python servmanager_agent.py --id $serverId --token $token > agent.log 2>&1 &
            """.trimIndent()
        }
    }
}