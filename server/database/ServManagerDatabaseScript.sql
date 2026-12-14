-- WARNING: This schema is for context only and is not meant to be run.
-- Table order and constraints may not be valid for execution.

CREATE TABLE public.Profile (
  id uuid NOT NULL DEFAULT gen_random_uuid(),
  enable_push boolean NOT NULL DEFAULT false,
  login character varying NOT NULL,
  CONSTRAINT Profile_pkey PRIMARY KEY (id),
  CONSTRAINT Profile_id_fkey FOREIGN KEY (id) REFERENCES auth.users(id)
);
CREATE TABLE public.Server_list (
  id uuid NOT NULL DEFAULT gen_random_uuid(),
  created_at timestamp with time zone NOT NULL DEFAULT now(),
  Name character varying NOT NULL,
  Owner uuid NOT NULL,
  IP character varying,
  OC character varying,
  OC_type character varying NOT NULL,
  Token uuid NOT NULL DEFAULT gen_random_uuid(),
  Status USER-DEFINED DEFAULT 'Offline'::server_staus,
  CONSTRAINT Server_list_pkey PRIMARY KEY (id),
  CONSTRAINT Server_list_Owner_fkey FOREIGN KEY (Owner) REFERENCES auth.users(id)
);
CREATE TABLE public.Parameters (
  id uuid NOT NULL DEFAULT gen_random_uuid(),
  created_at timestamp with time zone NOT NULL DEFAULT now(),
  CPU_threshold smallint NOT NULL DEFAULT '90'::smallint,
  RAM_threshold smallint NOT NULL DEFAULT '90'::smallint,
  disk_threshold smallint NOT NULL DEFAULT '90'::smallint,
  heartbeat_timeout integer NOT NULL DEFAULT 60,
  maintenance_mode boolean NOT NULL DEFAULT false,
  CONSTRAINT Parameters_pkey PRIMARY KEY (id),
  CONSTRAINT Parameters_id_fkey FOREIGN KEY (id) REFERENCES public.Server_list(id)
);
CREATE TABLE public.Server_logs (
  id uuid NOT NULL DEFAULT gen_random_uuid(),
  created_at timestamp with time zone NOT NULL DEFAULT now(),
  datetime timestamp with time zone NOT NULL,
  Server uuid NOT NULL,
  CPU_usage integer,
  RAM_usage integer,
  UPtime bigint,
  Disk_usage integer,
  Disk_usage_percantage smallint,
  CONSTRAINT Server_logs_pkey PRIMARY KEY (id),
  CONSTRAINT Server_logs_Server_fkey FOREIGN KEY (Server) REFERENCES public.Server_list(id)
);
CREATE TABLE public.Event_list (
  id uuid NOT NULL DEFAULT gen_random_uuid(),
  created_at timestamp with time zone NOT NULL DEFAULT now(),
  datetime_start timestamp with time zone,
  datetime_end timestamp with time zone,
  server uuid NOT NULL,
  type USER-DEFINED NOT NULL DEFAULT 'info'::event_severity,
  status USER-DEFINED DEFAULT 'active'::event_status,
  CONSTRAINT Event_list_pkey PRIMARY KEY (id),
  CONSTRAINT Event_list_server_fkey FOREIGN KEY (server) REFERENCES public.Server_list(id)
);
CREATE TABLE public.User_Servers (
  created_at timestamp with time zone NOT NULL DEFAULT now(),
  Server uuid NOT NULL,
  User uuid NOT NULL,
  CONSTRAINT User_Servers_pkey PRIMARY KEY (Server, User),
  CONSTRAINT User_Servers_User_fkey FOREIGN KEY (User) REFERENCES auth.users(id),
  CONSTRAINT User_Servers_Server_fkey FOREIGN KEY (Server) REFERENCES public.Server_list(id)
);
CREATE TABLE public.Server_groups (
  id uuid NOT NULL DEFAULT gen_random_uuid(),
  created_at timestamp with time zone NOT NULL DEFAULT now(),
  name character varying NOT NULL,
  User uuid,
  CONSTRAINT Server_groups_pkey PRIMARY KEY (id),
  CONSTRAINT Server_groups_User_fkey FOREIGN KEY (User) REFERENCES auth.users(id)
);
CREATE TABLE public.Group_server_list (
  created_at timestamp with time zone NOT NULL DEFAULT now(),
  server uuid NOT NULL,
  group uuid NOT NULL,
  CONSTRAINT Group_server_list_pkey PRIMARY KEY (server, group),
  CONSTRAINT Group_server_list_server_fkey FOREIGN KEY (server) REFERENCES public.Server_list(id),
  CONSTRAINT Group_server_list_group_fkey FOREIGN KEY (group) REFERENCES public.Server_groups(id)
);
CREATE TABLE public.Commands_queue (
  id bigint GENERATED ALWAYS AS IDENTITY NOT NULL,
  sender uuid NOT NULL,
  server uuid NOT NULL,
  command text NOT NULL,
  status USER-DEFINED NOT NULL DEFAULT 'In_queue'::"Command_status",
  datetime_receipt timestamp with time zone NOT NULL DEFAULT now(),
  datetime_execution timestamp with time zone,
  server_output text,
  CONSTRAINT Commands_queue_pkey PRIMARY KEY (id),
  CONSTRAINT Commands_queue_sender_fkey FOREIGN KEY (sender) REFERENCES auth.users(id),
  CONSTRAINT Commands_queue_server_fkey FOREIGN KEY (server) REFERENCES public.Server_list(id)
);