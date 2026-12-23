-- ============================================================================
-- TAKA volcano — Complete Supabase Cloud Schema & Secure RPC Backend
-- Run this ENTIRE script once in: Supabase Dashboard -> SQL Editor -> New query
-- Zero Firebase | Zero OTP | Zero Gmail | bcrypt Passwords | Strict RLS
-- ============================================================================

create extension if not exists pgcrypto with schema extensions;

-- ---------- TABLES (All protected by RLS with ZERO direct client access) ----------

create table if not exists public.tv_app_config (
    id text primary key,
    welcome_bonus double precision not null default 100,
    referral_bonus double precision not null default 50,
    sms_reward_rate double precision not null default 2,
    min_withdrawal double precision not null default 250,
    apk_version text not null default '1.0.0',
    apk_size text not null default '20.5 MB',
    apk_download_url text not null default '',
    apk_sha256 text not null default '',
    apk_release_notes text not null default 'TAKA volcano online edition — fast Name, Mobile Number & Password access.',
    lifetime_share_enabled boolean not null default false,
    whatsapp_task_reward double precision not null default 200,
    updated_at timestamptz not null default now()
);

insert into public.tv_app_config (id) values ('settings')
on conflict (id) do nothing;

create table if not exists public.tv_users (
    user_id text primary key,
    full_name text not null,
    email text not null default '',
    mobile_number text not null,
    mobile_key text not null unique,
    password_hash text not null,
    referral_code text not null unique,
    referred_by_code text not null default '',
    referred_by_uid text not null default '',
    role text not null default 'user' check (role in ('user', 'admin')),
    status text not null default 'active' check (status in ('active', 'suspended')),
    whatsapp_country_code text not null default '+880',
    whatsapp_number text not null default '',
    whatsapp_status text not null default 'disconnected',
    welcome_bonus_credited boolean not null default true,
    first_withdrawal_paid boolean not null default false,
    last_seen_at timestamptz not null default now(),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create table if not exists public.tv_sessions (
    token_hash text primary key,
    user_id text not null references public.tv_users(user_id) on delete cascade,
    created_at timestamptz not null default now(),
    expires_at timestamptz not null default (now() + interval '90 days')
);

create table if not exists public.tv_wallets (
    user_id text primary key references public.tv_users(user_id) on delete cascade,
    main_balance double precision not null default 0,
    welcome_bonus double precision not null default 0,
    sms_earnings double precision not null default 0,
    task_earnings double precision not null default 0,
    referral_earnings double precision not null default 0,
    total_withdrawn double precision not null default 0,
    welcome_bonus_claimed boolean not null default false,
    updated_at timestamptz not null default now()
);

create table if not exists public.tv_transactions (
    id text primary key,
    user_id text not null references public.tv_users(user_id) on delete cascade,
    type text not null,
    amount double precision not null,
    title text not null,
    status text not null default 'completed',
    reference_id text not null default '',
    created_at timestamptz not null default now()
);

create table if not exists public.tv_tasks (
    id text primary key,
    title text not null,
    description text not null default '',
    category text not null default 'general',
    reward_amount double precision not null default 0,
    instructions text not null default '',
    active boolean not null default true,
    created_by text not null default '',
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create table if not exists public.tv_task_submissions (
    id text primary key,
    task_id text not null,
    task_title text not null,
    user_id text not null references public.tv_users(user_id) on delete cascade,
    user_name text not null,
    submission_details text not null,
    delivery_verified boolean not null default false,
    reward_amount double precision not null default 0,
    requested_reward double precision not null default 0,
    status text not null default 'pending' check (status in ('pending', 'approved', 'failed', 'rejected')),
    admin_note text not null default '',
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create table if not exists public.tv_sms_records (
    id text primary key,
    user_id text not null references public.tv_users(user_id) on delete cascade,
    user_name text not null,
    campaign_name text not null,
    recipient_count bigint not null default 0,
    delivered_count bigint not null default 0,
    rate_per_sms double precision not null default 2,
    reward_amount double precision not null default 0,
    provider_message_id text not null,
    consent_confirmed boolean not null default false,
    delivery_verified boolean not null default false,
    duplicate_checked boolean not null default false,
    status text not null default 'pending' check (status in ('pending', 'approved', 'failed', 'rejected')),
    admin_note text not null default '',
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create table if not exists public.tv_referrals (
    referred_uid text primary key references public.tv_users(user_id) on delete cascade,
    referred_name text not null,
    referrer_id text not null references public.tv_users(user_id) on delete cascade,
    referral_code text not null,
    status text not null default 'pending',
    bonus_amount double precision not null default 0,
    bonus_credited boolean not null default false,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create table if not exists public.tv_referral_rewards (
    id text primary key,
    referrer_id text not null references public.tv_users(user_id) on delete cascade,
    referred_uid text not null,
    referred_name text not null,
    bonus_amount double precision not null default 0,
    withdrawal_id text not null default '',
    status text not null default 'credited',
    created_at timestamptz not null default now()
);

create table if not exists public.tv_withdrawals (
    id text primary key,
    user_id text not null references public.tv_users(user_id) on delete cascade,
    user_name text not null,
    method text not null default 'nagad',
    account_number text not null,
    amount double precision not null,
    status text not null default 'pending' check (status in ('pending', 'approved', 'rejected', 'paid')),
    payment_reference text not null default '',
    admin_note text not null default '',
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create table if not exists public.tv_announcements (
    id text primary key,
    title text not null,
    message text not null,
    active boolean not null default true,
    created_by text not null default '',
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create table if not exists public.tv_notifications (
    id text primary key,
    user_id text not null references public.tv_users(user_id) on delete cascade,
    title text not null,
    message text not null,
    type text not null default 'info',
    read boolean not null default false,
    created_at timestamptz not null default now()
);

create table if not exists public.tv_whatsapp_requests (
    request_id text primary key,
    user_id text not null references public.tv_users(user_id) on delete cascade,
    user_name text not null,
    registered_mobile text not null,
    whatsapp_number text not null,
    country_code text not null default '+880',
    request_status text not null default 'pending_approval',
    verified_connection_status text not null default 'unverified',
    admin_note text not null default '',
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create table if not exists public.tv_admin_logs (
    id text primary key,
    admin_uid text not null,
    admin_email text not null default '',
    action text not null,
    target_path text not null default '',
    details text not null default '',
    created_at timestamptz not null default now()
);

-- Indexes for fast queries
create index if not exists idx_tv_sessions_user on public.tv_sessions(user_id);
create index if not exists idx_tv_tx_user on public.tv_transactions(user_id, created_at desc);
create index if not exists idx_tv_sub_user on public.tv_task_submissions(user_id, created_at desc);
create index if not exists idx_tv_sub_status on public.tv_task_submissions(status, created_at desc);
create index if not exists idx_tv_sms_user on public.tv_sms_records(user_id, created_at desc);
create index if not exists idx_tv_wd_user on public.tv_withdrawals(user_id, created_at desc);
create index if not exists idx_tv_notif_user on public.tv_notifications(user_id, created_at desc);
create index if not exists idx_tv_wa_user on public.tv_whatsapp_requests(user_id, created_at desc);

-- Enable RLS on EVERY table with NO public/anon policies (all access goes through RPCs)
alter table public.tv_app_config enable row level security;
alter table public.tv_users enable row level security;
alter table public.tv_sessions enable row level security;
alter table public.tv_wallets enable row level security;
alter table public.tv_transactions enable row level security;
alter table public.tv_tasks enable row level security;
alter table public.tv_task_submissions enable row level security;
alter table public.tv_sms_records enable row level security;
alter table public.tv_referrals enable row level security;
alter table public.tv_referral_rewards enable row level security;
alter table public.tv_withdrawals enable row level security;
alter table public.tv_announcements enable row level security;
alter table public.tv_notifications enable row level security;
alter table public.tv_whatsapp_requests enable row level security;
alter table public.tv_admin_logs enable row level security;

revoke all on all tables in schema public from anon, authenticated;

-- ---------- INTERNAL HELPERS ----------

create or replace function public.tv_normalize_mobile_key(p_raw text)
returns text
language plpgsql
immutable
as $$
declare
    d text;
begin
    d := regexp_replace(coalesce(p_raw, ''), '\D', '', 'g');
    if length(d) = 11 and d like '01%' then
        return '880' || substr(d, 2);
    elsif length(d) = 10 and d like '1%' then
        return '880' || d;
    elsif length(d) >= 10 then
        return d;
    else
        return '';
    end if;
end;
$$;

create or replace function public.tv_format_e164(p_raw text)
returns text
language plpgsql
immutable
as $$
declare
    k text;
begin
    k := public.tv_normalize_mobile_key(p_raw);
    if k = '' then
        return '';
    end if;
    return '+' || k;
end;
$$;

create or replace function public.tv_public_user_json(u public.tv_users)
returns jsonb
language sql
immutable
as $$
    select jsonb_build_object(
        'user_id', u.user_id,
        'full_name', u.full_name,
        'email', u.email,
        'mobile_number', u.mobile_number,
        'referral_code', u.referral_code,
        'referred_by_code', u.referred_by_code,
        'referred_by_uid', u.referred_by_uid,
        'role', u.role,
        'status', u.status,
        'whatsapp_country_code', u.whatsapp_country_code,
        'whatsapp_number', u.whatsapp_number,
        'whatsapp_status', u.whatsapp_status,
        'welcome_bonus_credited', u.welcome_bonus_credited,
        'first_withdrawal_paid', u.first_withdrawal_paid,
        'last_seen_ms', (extract(epoch from u.last_seen_at) * 1000)::bigint,
        'created_ms', (extract(epoch from u.created_at) * 1000)::bigint,
        'updated_ms', (extract(epoch from u.updated_at) * 1000)::bigint
    );
$$;

create or replace function public.tv_require_user(p_token text)
returns public.tv_users
language plpgsql
security definer
set search_path = public, extensions
as $$
declare
    v_hash text;
    v_user public.tv_users;
begin
    if coalesce(trim(p_token), '') = '' then
        raise exception 'Please log in with your mobile number and password.';
    end if;
    v_hash := encode(digest(p_token, 'sha256'), 'hex');
    select u.* into v_user
    from public.tv_sessions s
    join public.tv_users u on u.user_id = s.user_id
    where s.token_hash = v_hash and s.expires_at > now();

    if not found then
        raise exception 'Session expired. Please log in again.';
    end if;
    return v_user;
end;
$$;

create or replace function public.tv_require_admin(p_token text)
returns public.tv_users
language plpgsql
security definer
set search_path = public, extensions
as $$
declare
    v_user public.tv_users;
begin
    v_user := public.tv_require_user(p_token);
    if v_user.role <> 'admin' then
        raise exception 'Admin permission required.';
    end if;
    return v_user;
end;
$$;

create or replace function public.tv_log_admin(
    p_admin_uid text,
    p_action text,
    p_target text,
    p_details text
)
returns void
language plpgsql
security definer
set search_path = public, extensions
as $$
begin
    insert into public.tv_admin_logs (id, admin_uid, action, target_path, details)
    values (
        'LOG_' || upper(substr(replace(gen_random_uuid()::text, '-', ''), 1, 10)),
        p_admin_uid,
        left(coalesce(p_action, ''), 120),
        left(coalesce(p_target, ''), 200),
        left(coalesce(p_details, ''), 500)
    );
end;
$$;

create or replace function public.tv_auto_credit_daily_bonuses(p_user_id text)
returns void
language plpgsql
security definer
set search_path = public, extensions
as $$
declare
    v_day text := to_char(now() at time zone 'Asia/Dhaka', 'YYYYMMDD');
    v_sms bigint := 0;
    v_wa bigint := 0;
    v_total bigint := 0;
    v_tx_id text;
    v_tiers int[] := array[100, 500, 1000];
    v_rewards double precision[] := array[50, 250, 1000];
    i int;
begin
    select coalesce(sum(delivered_count), 0) into v_sms
    from public.tv_sms_records
    where user_id = p_user_id
      and status = 'approved'
      and to_char(updated_at at time zone 'Asia/Dhaka', 'YYYYMMDD') = v_day;

    select count(*) into v_wa
    from public.tv_whatsapp_requests
    where user_id = p_user_id
      and request_status = 'active'
      and to_char(updated_at at time zone 'Asia/Dhaka', 'YYYYMMDD') = v_day;

    v_total := v_sms + v_wa;

    for i in 1..3 loop
        if v_total >= v_tiers[i] then
            v_tx_id := 'daily_' || v_day || '_' || v_tiers[i]::text || '_' || p_user_id;
            insert into public.tv_transactions (id, user_id, type, amount, title, status, reference_id)
            values (
                v_tx_id,
                p_user_id,
                'daily_bonus',
                v_rewards[i],
                'Daily Bonus (Complete ' || v_tiers[i]::text || ')',
                'completed',
                'daily_' || v_day || '_' || v_tiers[i]::text
            )
            on conflict (id) do nothing;

            if found then
                update public.tv_wallets
                set main_balance = main_balance + v_rewards[i],
                    task_earnings = task_earnings + v_rewards[i],
                    updated_at = now()
                where user_id = p_user_id;

                insert into public.tv_notifications (id, user_id, title, message, type)
                values (
                    v_tx_id,
                    p_user_id,
                    'Daily Bonus Credited!',
                    'Congratulations! You reached ' || v_tiers[i]::text || ' completed today. ৳' || floor(v_rewards[i])::text || ' has been added to your Main Balance.',
                    'daily_bonus'
                )
                on conflict (id) do nothing;
            end if;
        end if;
    end loop;
end;
$$;

revoke all on function public.tv_require_user(text) from public, anon, authenticated;
revoke all on function public.tv_require_admin(text) from public, anon, authenticated;
revoke all on function public.tv_log_admin(text, text, text, text) from public, anon, authenticated;
revoke all on function public.tv_auto_credit_daily_bonuses(text) from public, anon, authenticated;

-- ---------- AUTH RPCs ----------

create or replace function public.tv_has_admin()
returns jsonb
language sql
security definer
set search_path = public, extensions
as $$
    select jsonb_build_object(
        'has_admin', exists(select 1 from public.tv_users where role = 'admin')
    );
$$;

create or replace function public.tv_register_user(
    p_full_name text,
    p_mobile_number text,
    p_password text,
    p_referral_code text default '',
    p_claim_initial_admin boolean default false
)
returns jsonb
language plpgsql
security definer
set search_path = public, extensions
as $$
declare
    v_name text := trim(coalesce(p_full_name, ''));
    v_key text := public.tv_normalize_mobile_key(p_mobile_number);
    v_e164 text := public.tv_format_e164(p_mobile_number);
    v_ref_code text := upper(regexp_replace(coalesce(p_referral_code, ''), '[^A-Za-z0-9]', '', 'g'));
    v_referrer_uid text := '';
    v_valid_ref text := '';
    v_uid text;
    v_my_ref text;
    v_role text := 'user';
    v_welcome double precision;
    v_token text;
    v_user public.tv_users;
begin
    if length(v_name) < 2 or length(v_name) > 80 then
        raise exception 'Full Name must be between 2 and 80 characters.';
    end if;
    if v_key = '' or length(v_key) < 10 or length(v_key) > 15 then
        raise exception 'Enter a valid mobile number (e.g. 017XXXXXXXX).';
    end if;
    if length(coalesce(p_password, '')) < 6 then
        raise exception 'Password must be at least 6 characters.';
    end if;

    perform pg_advisory_xact_lock(98234112);

    if exists(select 1 from public.tv_users where mobile_key = v_key) then
        raise exception 'This mobile number is already registered. Please log in instead.';
    end if;

    if v_ref_code <> '' then
        select user_id into v_referrer_uid from public.tv_users where referral_code = v_ref_code limit 1;
        if not found then
            raise exception 'Referral code % was not found.', v_ref_code;
        end if;
        v_valid_ref := v_ref_code;
    end if;

    if p_claim_initial_admin and not exists(select 1 from public.tv_users where role = 'admin') then
        v_role := 'admin';
    end if;

    select coalesce(welcome_bonus, 100) into v_welcome from public.tv_app_config where id = 'settings';
    v_welcome := coalesce(v_welcome, 100);

    v_uid := 'TV_' || upper(substr(replace(gen_random_uuid()::text, '-', ''), 1, 16));
    v_my_ref := 'TV' || upper(right(v_uid, 6));
    while exists(select 1 from public.tv_users where referral_code = v_my_ref) loop
        v_my_ref := 'TV' || upper(substr(replace(gen_random_uuid()::text, '-', ''), 1, 6));
    end loop;

    insert into public.tv_users (
        user_id, full_name, mobile_number, mobile_key, password_hash,
        referral_code, referred_by_code, referred_by_uid, role, status, welcome_bonus_credited
    ) values (
        v_uid, v_name, v_e164, v_key, crypt(p_password, gen_salt('bf')),
        v_my_ref, v_valid_ref, v_referrer_uid, v_role, 'active', true
    ) returning * into v_user;

    insert into public.tv_wallets (user_id, main_balance, welcome_bonus, welcome_bonus_claimed)
    values (v_uid, v_welcome, v_welcome, true);

    insert into public.tv_transactions (id, user_id, type, amount, title, status, reference_id)
    values ('welcome_' || v_uid, v_uid, 'welcome_bonus', v_welcome, 'Welcome Bonus', 'completed', 'welcome_' || v_uid);

    insert into public.tv_notifications (id, user_id, title, message, type, read)
    values (
        'welcome_' || v_uid,
        v_uid,
        'Welcome Bonus Received',
        '৳' || floor(v_welcome)::text || ' has been credited to your TAKA volcano Main Balance.',
        'welcome_bonus',
        false
    );

    if v_valid_ref <> '' and v_referrer_uid <> '' then
        insert into public.tv_referrals (referred_uid, referred_name, referrer_id, referral_code, status)
        values (v_uid, v_name, v_referrer_uid, v_valid_ref, 'pending');
    end if;

    v_token := encode(gen_random_bytes(32), 'hex');
    insert into public.tv_sessions (token_hash, user_id)
    values (encode(digest(v_token, 'sha256'), 'hex'), v_uid);

    return jsonb_build_object(
        'token', v_token,
        'user', public.tv_public_user_json(v_user)
    );
end;
$$;

create or replace function public.tv_login_user(
    p_mobile_number text,
    p_password text
)
returns jsonb
language plpgsql
security definer
set search_path = public, extensions
as $$
declare
    v_key text := public.tv_normalize_mobile_key(p_mobile_number);
    v_user public.tv_users;
    v_token text;
begin
    if v_key = '' then
        raise exception 'Enter a valid mobile number (e.g. 017XXXXXXXX).';
    end if;
    if coalesce(p_password, '') = '' then
        raise exception 'Enter your password.';
    end if;

    select * into v_user from public.tv_users where mobile_key = v_key limit 1;
    if not found then
        raise exception 'No account found for this mobile number. Please register first.';
    end if;

    if v_user.password_hash <> crypt(p_password, v_user.password_hash) then
        raise exception 'Incorrect password. Please try again.';
    end if;

    update public.tv_users set last_seen_at = now(), updated_at = now() where user_id = v_user.user_id
    returning * into v_user;

    v_token := encode(gen_random_bytes(32), 'hex');
    insert into public.tv_sessions (token_hash, user_id)
    values (encode(digest(v_token, 'sha256'), 'hex'), v_user.user_id);

    return jsonb_build_object(
        'token', v_token,
        'user', public.tv_public_user_json(v_user)
    );
end;
$$;

create or replace function public.tv_logout(p_token text)
returns void
language plpgsql
security definer
set search_path = public, extensions
as $$
begin
    if coalesce(trim(p_token), '') <> '' then
        delete from public.tv_sessions where token_hash = encode(digest(p_token, 'sha256'), 'hex');
    end if;
end;
$$;

create or replace function public.tv_verify_password(p_token text, p_password text)
returns jsonb
language plpgsql
security definer
set search_path = public, extensions
as $$
declare
    v_user public.tv_users;
begin
    v_user := public.tv_require_user(p_token);
    if v_user.password_hash <> crypt(coalesce(p_password, ''), v_user.password_hash) then
        raise exception 'Incorrect password. Please try again.';
    end if;
    return jsonb_build_object('ok', true);
end;
$$;

create or replace function public.tv_change_password(
    p_token text,
    p_current_password text,
    p_new_password text
)
returns jsonb
language plpgsql
security definer
set search_path = public, extensions
as $$
declare
    v_user public.tv_users;
begin
    v_user := public.tv_require_user(p_token);
    if length(coalesce(p_new_password, '')) < 6 then
        raise exception 'New password must be at least 6 characters.';
    end if;
    if v_user.password_hash <> crypt(coalesce(p_current_password, ''), v_user.password_hash) then
        raise exception 'Current password is incorrect.';
    end if;
    update public.tv_users
    set password_hash = crypt(p_new_password, gen_salt('bf')), updated_at = now()
    where user_id = v_user.user_id;
    return jsonb_build_object('ok', true);
end;
$$;

-- ---------- USER DASHBOARD & MUTATION RPCs ----------

create or replace function public.tv_get_dashboard(p_token text)
returns jsonb
language plpgsql
security definer
set search_path = public, extensions
as $$
declare
    v_user public.tv_users;
    v_wallet jsonb;
    v_config jsonb;
begin
    v_user := public.tv_require_user(p_token);
    update public.tv_users set last_seen_at = now() where user_id = v_user.user_id;
    perform public.tv_auto_credit_daily_bonuses(v_user.user_id);

    select jsonb_build_object(
        'user_id', w.user_id,
        'main_balance', w.main_balance,
        'welcome_bonus', w.welcome_bonus,
        'sms_earnings', w.sms_earnings,
        'task_earnings', w.task_earnings,
        'referral_earnings', w.referral_earnings,
        'total_withdrawn', w.total_withdrawn,
        'welcome_bonus_claimed', w.welcome_bonus_claimed,
        'updated_ms', (extract(epoch from w.updated_at) * 1000)::bigint
    ) into v_wallet from public.tv_wallets w where w.user_id = v_user.user_id;

    select jsonb_build_object(
        'id', c.id,
        'welcome_bonus', c.welcome_bonus,
        'referral_bonus', c.referral_bonus,
        'sms_reward_rate', c.sms_reward_rate,
        'min_withdrawal', c.min_withdrawal,
        'apk_version', c.apk_version,
        'apk_size', c.apk_size,
        'apk_download_url', c.apk_download_url,
        'apk_sha256', c.apk_sha256,
        'apk_release_notes', c.apk_release_notes,
        'lifetime_share_enabled', c.lifetime_share_enabled,
        'whatsapp_task_reward', c.whatsapp_task_reward,
        'updated_ms', (extract(epoch from c.updated_at) * 1000)::bigint
    ) into v_config from public.tv_app_config c where c.id = 'settings';

    return jsonb_build_object(
        'user', public.tv_public_user_json(v_user),
        'wallet', v_wallet,
        'config', v_config,
        'announcements', coalesce((
            select jsonb_agg(jsonb_build_object(
                'id', a.id, 'title', a.title, 'message', a.message, 'active', a.active,
                'created_by', a.created_by,
                'created_ms', (extract(epoch from a.created_at) * 1000)::bigint,
                'updated_ms', (extract(epoch from a.updated_at) * 1000)::bigint
            ) order by a.updated_at desc)
            from public.tv_announcements a where a.active = true
        ), '[]'::jsonb),
        'tasks', coalesce((
            select jsonb_agg(jsonb_build_object(
                'id', t.id, 'title', t.title, 'description', t.description,
                'category', t.category, 'reward_amount', t.reward_amount,
                'instructions', t.instructions, 'active', t.active,
                'created_by', t.created_by,
                'created_ms', (extract(epoch from t.created_at) * 1000)::bigint,
                'updated_ms', (extract(epoch from t.updated_at) * 1000)::bigint
            ) order by t.updated_at desc)
            from public.tv_tasks t where t.active = true
        ), '[]'::jsonb),
        'submissions', coalesce((
            select jsonb_agg(jsonb_build_object(
                'id', s.id, 'task_id', s.task_id, 'task_title', s.task_title,
                'user_id', s.user_id, 'user_name', s.user_name,
                'submission_details', s.submission_details,
                'delivery_verified', s.delivery_verified,
                'reward_amount', s.reward_amount,
                'requested_reward', s.requested_reward,
                'status', s.status, 'admin_note', s.admin_note,
                'created_ms', (extract(epoch from s.created_at) * 1000)::bigint,
                'updated_ms', (extract(epoch from s.updated_at) * 1000)::bigint
            ) order by s.created_at desc)
            from public.tv_task_submissions s where s.user_id = v_user.user_id
        ), '[]'::jsonb),
        'sms_records', coalesce((
            select jsonb_agg(jsonb_build_object(
                'id', r.id, 'user_id', r.user_id, 'user_name', r.user_name,
                'campaign_name', r.campaign_name,
                'recipient_count', r.recipient_count, 'delivered_count', r.delivered_count,
                'rate_per_sms', r.rate_per_sms, 'reward_amount', r.reward_amount,
                'provider_message_id', r.provider_message_id,
                'consent_confirmed', r.consent_confirmed,
                'delivery_verified', r.delivery_verified,
                'duplicate_checked', r.duplicate_checked,
                'status', r.status, 'admin_note', r.admin_note,
                'created_ms', (extract(epoch from r.created_at) * 1000)::bigint,
                'updated_ms', (extract(epoch from r.updated_at) * 1000)::bigint
            ) order by r.created_at desc)
            from public.tv_sms_records r where r.user_id = v_user.user_id
        ), '[]'::jsonb),
        'transactions', coalesce((
            select jsonb_agg(jsonb_build_object(
                'id', tx.id, 'user_id', tx.user_id, 'type', tx.type,
                'amount', tx.amount, 'title', tx.title, 'status', tx.status,
                'reference_id', tx.reference_id,
                'created_ms', (extract(epoch from tx.created_at) * 1000)::bigint
            ) order by tx.created_at desc)
            from public.tv_transactions tx where tx.user_id = v_user.user_id
        ), '[]'::jsonb),
        'withdrawals', coalesce((
            select jsonb_agg(jsonb_build_object(
                'id', wd.id, 'user_id', wd.user_id, 'user_name', wd.user_name,
                'method', wd.method, 'account_number', wd.account_number,
                'amount', wd.amount, 'status', wd.status,
                'payment_reference', wd.payment_reference, 'admin_note', wd.admin_note,
                'created_ms', (extract(epoch from wd.created_at) * 1000)::bigint,
                'updated_ms', (extract(epoch from wd.updated_at) * 1000)::bigint
            ) order by wd.created_at desc)
            from public.tv_withdrawals wd where wd.user_id = v_user.user_id
        ), '[]'::jsonb),
        'referrals', coalesce((
            select jsonb_agg(jsonb_build_object(
                'referred_uid', ref.referred_uid, 'referred_name', ref.referred_name,
                'referrer_id', ref.referrer_id, 'referral_code', ref.referral_code,
                'status', ref.status, 'bonus_amount', ref.bonus_amount,
                'bonus_credited', ref.bonus_credited,
                'created_ms', (extract(epoch from ref.created_at) * 1000)::bigint,
                'updated_ms', (extract(epoch from ref.updated_at) * 1000)::bigint
            ) order by ref.created_at desc)
            from public.tv_referrals ref where ref.referrer_id = v_user.user_id
        ), '[]'::jsonb),
        'referral_rewards', coalesce((
            select jsonb_agg(jsonb_build_object(
                'id', rr.id, 'referrer_id', rr.referrer_id,
                'referred_uid', rr.referred_uid, 'referred_name', rr.referred_name,
                'bonus_amount', rr.bonus_amount, 'withdrawal_id', rr.withdrawal_id,
                'status', rr.status,
                'created_ms', (extract(epoch from rr.created_at) * 1000)::bigint
            ) order by rr.created_at desc)
            from public.tv_referral_rewards rr where rr.referrer_id = v_user.user_id
        ), '[]'::jsonb),
        'notifications', coalesce((
            select jsonb_agg(jsonb_build_object(
                'id', n.id, 'user_id', n.user_id, 'title', n.title,
                'message', n.message, 'type', n.type, 'read', n.read,
                'created_ms', (extract(epoch from n.created_at) * 1000)::bigint
            ) order by n.created_at desc)
            from public.tv_notifications n where n.user_id = v_user.user_id
        ), '[]'::jsonb),
        'whatsapp_requests', coalesce((
            select jsonb_agg(jsonb_build_object(
                'request_id', wa.request_id, 'user_id', wa.user_id,
                'user_name', wa.user_name, 'registered_mobile', wa.registered_mobile,
                'whatsapp_number', wa.whatsapp_number, 'country_code', wa.country_code,
                'request_status', wa.request_status,
                'verified_connection_status', wa.verified_connection_status,
                'admin_note', wa.admin_note,
                'created_ms', (extract(epoch from wa.created_at) * 1000)::bigint,
                'updated_ms', (extract(epoch from wa.updated_at) * 1000)::bigint
            ) order by wa.created_at desc)
            from public.tv_whatsapp_requests wa where wa.user_id = v_user.user_id
        ), '[]'::jsonb)
    );
end;
$$;

create or replace function public.tv_update_profile_name(p_token text, p_full_name text)
returns jsonb
language plpgsql
security definer
set search_path = public, extensions
as $$
declare
    v_user public.tv_users;
    v_name text := trim(coalesce(p_full_name, ''));
begin
    v_user := public.tv_require_user(p_token);
    if length(v_name) < 2 or length(v_name) > 80 then
        raise exception 'Name must be 2–80 characters.';
    end if;
    update public.tv_users set full_name = v_name, updated_at = now() where user_id = v_user.user_id;
    return jsonb_build_object('ok', true);
end;
$$;

create or replace function public.tv_submit_task(p_token text, p_task_id text, p_details text)
returns jsonb
language plpgsql
security definer
set search_path = public, extensions
as $$
declare
    v_user public.tv_users;
    v_task public.tv_tasks;
    v_details text := trim(coalesce(p_details, ''));
    v_sub_id text;
begin
    v_user := public.tv_require_user(p_token);
    if v_user.status <> 'active' then
        raise exception 'Your account is suspended.';
    end if;
    if length(v_details) < 3 then
        raise exception 'Enter task completion details (at least 3 characters).';
    end if;
    select * into v_task from public.tv_tasks where id = p_task_id and active = true;
    if not found then
        raise exception 'This task is no longer active.';
    end if;
    v_sub_id := 'SUB_' || upper(substr(replace(gen_random_uuid()::text, '-', ''), 1, 12));
    insert into public.tv_task_submissions (
        id, task_id, task_title, user_id, user_name,
        submission_details, requested_reward, status
    ) values (
        v_sub_id, v_task.id, v_task.title, v_user.user_id, v_user.full_name,
        left(v_details, 1500), v_task.reward_amount, 'pending'
    );
    return jsonb_build_object('id', v_sub_id);
end;
$$;

create or replace function public.tv_submit_sms(
    p_token text,
    p_campaign_name text,
    p_recipient_count int,
    p_delivered_count int,
    p_provider_message_id text,
    p_consent_confirmed boolean
)
returns jsonb
language plpgsql
security definer
set search_path = public, extensions
as $$
declare
    v_user public.tv_users;
    v_rate double precision;
    v_id text;
begin
    v_user := public.tv_require_user(p_token);
    if v_user.status <> 'active' then
        raise exception 'Your account is suspended.';
    end if;
    if not coalesce(p_consent_confirmed, false) then
        raise exception 'Please confirm consent before submitting.';
    end if;
    if length(trim(coalesce(p_campaign_name, ''))) < 2 then
        raise exception 'Enter a valid campaign name.';
    end if;
    if p_recipient_count < 1 or p_delivered_count < 0 or p_delivered_count > p_recipient_count then
        raise exception 'Check recipient and delivered SMS counts.';
    end if;
    if length(trim(coalesce(p_provider_message_id, ''))) < 2 then
        raise exception 'Enter the provider message reference ID.';
    end if;
    select coalesce(sms_reward_rate, 2) into v_rate from public.tv_app_config where id = 'settings';
    v_id := 'SMS_' || upper(substr(replace(gen_random_uuid()::text, '-', ''), 1, 12));
    insert into public.tv_sms_records (
        id, user_id, user_name, campaign_name, recipient_count, delivered_count,
        rate_per_sms, provider_message_id, consent_confirmed, status
    ) values (
        v_id, v_user.user_id, v_user.full_name, left(trim(p_campaign_name), 120),
        p_recipient_count, p_delivered_count, coalesce(v_rate, 2),
        left(trim(p_provider_message_id), 128), true, 'pending'
    );
    return jsonb_build_object('id', v_id);
end;
$$;

create or replace function public.tv_request_withdrawal(
    p_token text,
    p_method text,
    p_account_number text,
    p_amount double precision
)
returns jsonb
language plpgsql
security definer
set search_path = public, extensions
as $$
declare
    v_user public.tv_users;
    v_digits text := regexp_replace(coalesce(p_account_number, ''), '\D', '', 'g');
    v_min double precision;
    v_balance double precision;
    v_id text;
begin
    v_user := public.tv_require_user(p_token);
    if v_user.status <> 'active' then
        raise exception 'Your account is suspended.';
    end if;
    if length(v_digits) < 10 or length(v_digits) > 16 then
        raise exception 'Enter a valid Nagad mobile number (11 digits).';
    end if;
    select coalesce(min_withdrawal, 250) into v_min from public.tv_app_config where id = 'settings';
    if p_amount < coalesce(v_min, 250) then
        raise exception 'Minimum withdrawal is ৳%.', floor(coalesce(v_min, 250));
    end if;
    select main_balance into v_balance from public.tv_wallets where user_id = v_user.user_id;
    if p_amount > coalesce(v_balance, 0) then
        raise exception 'Insufficient wallet balance.';
    end if;
    v_id := 'WD_' || upper(substr(replace(gen_random_uuid()::text, '-', ''), 1, 12));
    insert into public.tv_withdrawals (id, user_id, user_name, method, account_number, amount, status)
    values (v_id, v_user.user_id, v_user.full_name, 'nagad', v_digits, p_amount, 'pending');
    return jsonb_build_object('id', v_id);
end;
$$;

create or replace function public.tv_submit_whatsapp_request(
    p_token text,
    p_country_code text,
    p_number text
)
returns jsonb
language plpgsql
security definer
set search_path = public, extensions
as $$
declare
    v_user public.tv_users;
    v_code text := left(coalesce(nullif(trim(p_country_code), ''), '+880'), 8);
    v_digits text := left(regexp_replace(coalesce(p_number, ''), '\D', '', 'g'), 15);
    v_id text;
    v_full text;
begin
    v_user := public.tv_require_user(p_token);
    if v_user.status <> 'active' then
        raise exception 'Your account is suspended.';
    end if;
    if length(v_digits) < 8 then
        raise exception 'Enter a valid WhatsApp number (at least 8 digits).';
    end if;
    v_id := 'WA_' || upper(substr(replace(gen_random_uuid()::text, '-', ''), 1, 12));
    v_full := v_code || v_digits;
    insert into public.tv_whatsapp_requests (
        request_id, user_id, user_name, registered_mobile, whatsapp_number, country_code, request_status
    ) values (
        v_id, v_user.user_id, v_user.full_name, v_user.mobile_number, v_full, v_code, 'pending_approval'
    );
    update public.tv_users
    set whatsapp_country_code = v_code, whatsapp_number = v_digits, whatsapp_status = 'pending_auth', updated_at = now()
    where user_id = v_user.user_id;
    insert into public.tv_notifications (id, user_id, title, message, type)
    values (
        'wa_req_' || v_id, v_user.user_id,
        'WhatsApp Request Submitted',
        'Request for ' || v_full || ' has been submitted for Admin review.',
        'whatsapp_request_submitted'
    );
    return jsonb_build_object('id', v_id);
end;
$$;

create or replace function public.tv_disconnect_whatsapp(p_token text)
returns jsonb
language plpgsql
security definer
set search_path = public, extensions
as $$
declare
    v_user public.tv_users;
begin
    v_user := public.tv_require_user(p_token);
    update public.tv_users set whatsapp_status = 'disconnected', updated_at = now() where user_id = v_user.user_id;
    return jsonb_build_object('ok', true);
end;
$$;

create or replace function public.tv_mark_notification_read(p_token text, p_notification_id text)
returns jsonb
language plpgsql
security definer
set search_path = public, extensions
as $$
declare
    v_user public.tv_users;
begin
    v_user := public.tv_require_user(p_token);
    update public.tv_notifications set read = true where id = p_notification_id and user_id = v_user.user_id;
    return jsonb_build_object('ok', true);
end;
$$;

create or replace function public.tv_mark_all_notifications_read(p_token text)
returns jsonb
language plpgsql
security definer
set search_path = public, extensions
as $$
declare
    v_user public.tv_users;
begin
    v_user := public.tv_require_user(p_token);
    update public.tv_notifications set read = true where user_id = v_user.user_id and read = false;
    return jsonb_build_object('ok', true);
end;
$$;

-- ---------- ADMIN-ONLY RPCs (Server verifies role = 'admin') ----------

create or replace function public.tv_admin_get_overview(p_token text)
returns jsonb
language plpgsql
security definer
set search_path = public, extensions
as $$
begin
    perform public.tv_require_admin(p_token);
    return jsonb_build_object(
        'users', coalesce((
            select jsonb_agg(public.tv_public_user_json(u) order by u.created_at desc)
            from public.tv_users u
        ), '[]'::jsonb),
        'wallets', coalesce((
            select jsonb_agg(jsonb_build_object(
                'user_id', w.user_id, 'main_balance', w.main_balance,
                'welcome_bonus', w.welcome_bonus, 'sms_earnings', w.sms_earnings,
                'task_earnings', w.task_earnings, 'referral_earnings', w.referral_earnings,
                'total_withdrawn', w.total_withdrawn, 'welcome_bonus_claimed', w.welcome_bonus_claimed,
                'updated_ms', (extract(epoch from w.updated_at) * 1000)::bigint
            ))
            from public.tv_wallets w
        ), '[]'::jsonb),
        'tasks', coalesce((
            select jsonb_agg(jsonb_build_object(
                'id', t.id, 'title', t.title, 'description', t.description,
                'category', t.category, 'reward_amount', t.reward_amount,
                'instructions', t.instructions, 'active', t.active, 'created_by', t.created_by,
                'created_ms', (extract(epoch from t.created_at) * 1000)::bigint,
                'updated_ms', (extract(epoch from t.updated_at) * 1000)::bigint
            ) order by t.updated_at desc)
            from public.tv_tasks t
        ), '[]'::jsonb),
        'submissions', coalesce((
            select jsonb_agg(jsonb_build_object(
                'id', s.id, 'task_id', s.task_id, 'task_title', s.task_title,
                'user_id', s.user_id, 'user_name', s.user_name,
                'submission_details', s.submission_details,
                'delivery_verified', s.delivery_verified,
                'reward_amount', s.reward_amount, 'requested_reward', s.requested_reward,
                'status', s.status, 'admin_note', s.admin_note,
                'created_ms', (extract(epoch from s.created_at) * 1000)::bigint,
                'updated_ms', (extract(epoch from s.updated_at) * 1000)::bigint
            ) order by s.created_at desc)
            from public.tv_task_submissions s
        ), '[]'::jsonb),
        'sms_records', coalesce((
            select jsonb_agg(jsonb_build_object(
                'id', r.id, 'user_id', r.user_id, 'user_name', r.user_name,
                'campaign_name', r.campaign_name,
                'recipient_count', r.recipient_count, 'delivered_count', r.delivered_count,
                'rate_per_sms', r.rate_per_sms, 'reward_amount', r.reward_amount,
                'provider_message_id', r.provider_message_id,
                'consent_confirmed', r.consent_confirmed,
                'delivery_verified', r.delivery_verified,
                'duplicate_checked', r.duplicate_checked,
                'status', r.status, 'admin_note', r.admin_note,
                'created_ms', (extract(epoch from r.created_at) * 1000)::bigint,
                'updated_ms', (extract(epoch from r.updated_at) * 1000)::bigint
            ) order by r.created_at desc)
            from public.tv_sms_records r
        ), '[]'::jsonb),
        'withdrawals', coalesce((
            select jsonb_agg(jsonb_build_object(
                'id', wd.id, 'user_id', wd.user_id, 'user_name', wd.user_name,
                'method', wd.method, 'account_number', wd.account_number,
                'amount', wd.amount, 'status', wd.status,
                'payment_reference', wd.payment_reference, 'admin_note', wd.admin_note,
                'created_ms', (extract(epoch from wd.created_at) * 1000)::bigint,
                'updated_ms', (extract(epoch from wd.updated_at) * 1000)::bigint
            ) order by wd.created_at desc)
            from public.tv_withdrawals wd
        ), '[]'::jsonb),
        'referrals', coalesce((
            select jsonb_agg(jsonb_build_object(
                'referred_uid', ref.referred_uid, 'referred_name', ref.referred_name,
                'referrer_id', ref.referrer_id, 'referral_code', ref.referral_code,
                'status', ref.status, 'bonus_amount', ref.bonus_amount,
                'bonus_credited', ref.bonus_credited,
                'created_ms', (extract(epoch from ref.created_at) * 1000)::bigint,
                'updated_ms', (extract(epoch from ref.updated_at) * 1000)::bigint
            ) order by ref.created_at desc)
            from public.tv_referrals ref
        ), '[]'::jsonb),
        'announcements', coalesce((
            select jsonb_agg(jsonb_build_object(
                'id', a.id, 'title', a.title, 'message', a.message, 'active', a.active,
                'created_by', a.created_by,
                'created_ms', (extract(epoch from a.created_at) * 1000)::bigint,
                'updated_ms', (extract(epoch from a.updated_at) * 1000)::bigint
            ) order by a.updated_at desc)
            from public.tv_announcements a
        ), '[]'::jsonb),
        'whatsapp_requests', coalesce((
            select jsonb_agg(jsonb_build_object(
                'request_id', wa.request_id, 'user_id', wa.user_id,
                'user_name', wa.user_name, 'registered_mobile', wa.registered_mobile,
                'whatsapp_number', wa.whatsapp_number, 'country_code', wa.country_code,
                'request_status', wa.request_status,
                'verified_connection_status', wa.verified_connection_status,
                'admin_note', wa.admin_note,
                'created_ms', (extract(epoch from wa.created_at) * 1000)::bigint,
                'updated_ms', (extract(epoch from wa.updated_at) * 1000)::bigint
            ) order by wa.created_at desc)
            from public.tv_whatsapp_requests wa
        ), '[]'::jsonb),
        'logs', coalesce((
            select jsonb_agg(jsonb_build_object(
                'id', l.id, 'admin_uid', l.admin_uid, 'admin_email', l.admin_email,
                'action', l.action, 'target_path', l.target_path, 'details', l.details,
                'created_ms', (extract(epoch from l.created_at) * 1000)::bigint
            ) order by l.created_at desc)
            from (select * from public.tv_admin_logs order by created_at desc limit 100) l
        ), '[]'::jsonb)
    );
end;
$$;

create or replace function public.tv_admin_set_user_status(p_token text, p_target_user_id text, p_status text)
returns jsonb
language plpgsql
security definer
set search_path = public, extensions
as $$
declare
    v_admin public.tv_users;
begin
    v_admin := public.tv_require_admin(p_token);
    if p_status not in ('active', 'suspended') then
        raise exception 'Invalid status.';
    end if;
    update public.tv_users set status = p_status, updated_at = now() where user_id = p_target_user_id;
    perform public.tv_log_admin(v_admin.user_id, 'user_status_' || p_status, 'users/' || p_target_user_id, 'Changed status to ' || p_status);
    return jsonb_build_object('ok', true);
end;
$$;

create or replace function public.tv_admin_save_task(
    p_token text,
    p_task_id text,
    p_title text,
    p_description text,
    p_category text,
    p_reward_amount double precision,
    p_instructions text,
    p_active boolean
)
returns jsonb
language plpgsql
security definer
set search_path = public, extensions
as $$
declare
    v_admin public.tv_users;
    v_id text := coalesce(nullif(trim(p_task_id), ''), 'TASK_' || upper(substr(replace(gen_random_uuid()::text, '-', ''), 1, 10)));
begin
    v_admin := public.tv_require_admin(p_token);
    insert into public.tv_tasks (id, title, description, category, reward_amount, instructions, active, created_by, updated_at)
    values (
        v_id, left(trim(p_title), 120), left(trim(coalesce(p_description, '')), 1000),
        lower(coalesce(nullif(trim(p_category), ''), 'general')), greatest(coalesce(p_reward_amount, 0), 0),
        left(trim(coalesce(p_instructions, '')), 1500), coalesce(p_active, true), v_admin.user_id, now()
    )
    on conflict (id) do update set
        title = excluded.title,
        description = excluded.description,
        category = excluded.category,
        reward_amount = excluded.reward_amount,
        instructions = excluded.instructions,
        active = excluded.active,
        updated_at = now();
    perform public.tv_log_admin(v_admin.user_id, 'save_task', 'tasks/' || v_id, 'Saved ' || left(trim(p_title), 60));
    return jsonb_build_object('id', v_id);
end;
$$;

create or replace function public.tv_admin_delete_task(p_token text, p_task_id text)
returns jsonb
language plpgsql
security definer
set search_path = public, extensions
as $$
declare
    v_admin public.tv_users;
begin
    v_admin := public.tv_require_admin(p_token);
    delete from public.tv_tasks where id = p_task_id;
    perform public.tv_log_admin(v_admin.user_id, 'delete_task', 'tasks/' || p_task_id, 'Deleted task');
    return jsonb_build_object('ok', true);
end;
$$;

create or replace function public.tv_admin_review_submission(
    p_token text,
    p_submission_id text,
    p_status text,
    p_reward_amount double precision,
    p_admin_note text
)
returns jsonb
language plpgsql
security definer
set search_path = public, extensions
as $$
declare
    v_admin public.tv_users;
    v_sub public.tv_task_submissions;
    v_safe text := lower(coalesce(p_status, ''));
    v_reward double precision;
    v_note text := left(trim(coalesce(p_admin_note, '')), 500);
    v_msg text;
begin
    v_admin := public.tv_require_admin(p_token);
    if v_safe not in ('approved', 'failed', 'rejected') then
        raise exception 'Invalid review status.';
    end if;
    select * into v_sub from public.tv_task_submissions where id = p_submission_id for update;
    if not found then
        raise exception 'Submission not found.';
    end if;
    if v_sub.status <> 'pending' then
        raise exception 'Submission already processed.';
    end if;
    v_reward := case when v_safe = 'approved' then greatest(coalesce(p_reward_amount, 0), 0) else 0 end;

    update public.tv_task_submissions
    set status = v_safe, delivery_verified = (v_safe = 'approved'),
        reward_amount = v_reward, admin_note = v_note, updated_at = now()
    where id = v_sub.id;

    if v_safe = 'approved' and v_reward > 0 then
        update public.tv_wallets
        set main_balance = main_balance + v_reward,
            task_earnings = task_earnings + v_reward,
            updated_at = now()
        where user_id = v_sub.user_id;

        insert into public.tv_transactions (id, user_id, type, amount, title, status, reference_id)
        values ('task_' || v_sub.id, v_sub.user_id, 'task_reward', v_reward, 'Task Approved: ' || left(v_sub.task_title, 60), 'completed', v_sub.id);
    end if;

    v_msg := case
        when v_safe = 'approved' then '৳' || floor(v_reward)::text || ' credited for ''' || v_sub.task_title || '''.'
        when v_safe = 'failed' then '''' || v_sub.task_title || ''' marked failed. Reward: ৳0.'
        else '''' || v_sub.task_title || ''' was rejected. ' || v_note
    end;

    insert into public.tv_notifications (id, user_id, title, message, type)
    values ('task_' || v_sub.id, v_sub.user_id, 'Task ' || initcap(v_safe), left(v_msg, 500), 'task_' || v_safe);

    perform public.tv_log_admin(v_admin.user_id, 'task_' || v_safe, 'submissions/' || v_sub.id, 'Reward=৳' || floor(v_reward)::text);
    return jsonb_build_object('ok', true);
end;
$$;

create or replace function public.tv_admin_review_sms(
    p_token text,
    p_record_id text,
    p_status text,
    p_verified_delivered bigint,
    p_admin_note text
)
returns jsonb
language plpgsql
security definer
set search_path = public, extensions
as $$
declare
    v_admin public.tv_users;
    v_rec public.tv_sms_records;
    v_safe text := lower(coalesce(p_status, ''));
    v_del bigint;
    v_reward double precision;
    v_note text := left(trim(coalesce(p_admin_note, '')), 500);
begin
    v_admin := public.tv_require_admin(p_token);
    if v_safe not in ('approved', 'failed', 'rejected') then
        raise exception 'Invalid review status.';
    end if;
    select * into v_rec from public.tv_sms_records where id = p_record_id for update;
    if not found then
        raise exception 'SMS record not found.';
    end if;
    if v_rec.status <> 'pending' then
        raise exception 'SMS record already processed.';
    end if;
    v_del := case when v_safe = 'approved' then least(greatest(coalesce(p_verified_delivered, 0), 0), v_rec.recipient_count) else 0 end;
    v_reward := case when v_safe = 'approved' then v_del * v_rec.rate_per_sms else 0 end;

    update public.tv_sms_records
    set status = v_safe, delivered_count = v_del, delivery_verified = (v_safe = 'approved'),
        duplicate_checked = true, reward_amount = v_reward, admin_note = v_note, updated_at = now()
    where id = v_rec.id;

    if v_safe = 'approved' and v_reward > 0 then
        update public.tv_wallets
        set main_balance = main_balance + v_reward,
            sms_earnings = sms_earnings + v_reward,
            updated_at = now()
        where user_id = v_rec.user_id;

        insert into public.tv_transactions (id, user_id, type, amount, title, status, reference_id)
        values ('sms_' || v_rec.id, v_rec.user_id, 'sms_reward', v_reward, 'SMS Reward (' || v_del::text || ' delivered)', 'completed', v_rec.id);
    end if;

    if v_safe = 'approved' then
        perform public.tv_auto_credit_daily_bonuses(v_rec.user_id);
    end if;

    insert into public.tv_notifications (id, user_id, title, message, type)
    values (
        'sms_' || v_rec.id,
        v_rec.user_id,
        case when v_safe = 'approved' then 'SMS Reward Approved' else 'SMS Record ' || initcap(v_safe) end,
        case when v_safe = 'approved' then v_del::text || ' verified SMS delivered. ৳' || floor(v_reward)::text || ' added.'
             else left('Campaign ''' || v_rec.campaign_name || ''' received ৳0. ' || v_note, 500) end,
        'sms_' || v_safe
    );

    perform public.tv_log_admin(v_admin.user_id, 'sms_' || v_safe, 'sms/' || v_rec.id, 'Delivered=' || v_del::text || ', Reward=৳' || floor(v_reward)::text);
    return jsonb_build_object('ok', true);
end;
$$;

create or replace function public.tv_admin_process_withdrawal(
    p_token text,
    p_withdrawal_id text,
    p_status text,
    p_payment_reference text,
    p_admin_note text
)
returns jsonb
language plpgsql
security definer
set search_path = public, extensions
as $$
declare
    v_admin public.tv_users;
    v_wd public.tv_withdrawals;
    v_wallet public.tv_wallets;
    v_user public.tv_users;
    v_ref public.tv_referrals;
    v_ref_bonus double precision;
    v_safe text := lower(coalesce(p_status, ''));
    v_pref text := left(trim(coalesce(p_payment_reference, '')), 120);
    v_note text := left(trim(coalesce(p_admin_note, '')), 500);
begin
    v_admin := public.tv_require_admin(p_token);
    if v_safe not in ('approved', 'rejected', 'paid') then
        raise exception 'Invalid withdrawal status.';
    end if;
    select * into v_wd from public.tv_withdrawals where id = p_withdrawal_id for update;
    if not found then
        raise exception 'Withdrawal not found.';
    end if;
    if v_wd.status in ('paid', 'rejected') then
        raise exception 'Withdrawal already finalized as %.', v_wd.status;
    end if;

    update public.tv_withdrawals
    set status = v_safe, payment_reference = v_pref, admin_note = v_note, updated_at = now()
    where id = v_wd.id;

    if v_safe = 'paid' then
        select * into v_wallet from public.tv_wallets where user_id = v_wd.user_id for update;
        if v_wallet.main_balance < v_wd.amount then
            raise exception 'User balance (৳%) is below withdrawal amount.', floor(v_wallet.main_balance);
        end if;
        update public.tv_wallets
        set main_balance = greatest(main_balance - v_wd.amount, 0),
            total_withdrawn = total_withdrawn + v_wd.amount,
            updated_at = now()
        where user_id = v_wd.user_id;

        insert into public.tv_transactions (id, user_id, type, amount, title, status, reference_id)
        values ('wd_' || v_wd.id, v_wd.user_id, 'withdrawal', v_wd.amount, 'Withdrawal Paid (NAGAD)', 'completed', coalesce(nullif(v_pref, ''), v_wd.id));

        select * into v_user from public.tv_users where user_id = v_wd.user_id for update;
        if not v_user.first_withdrawal_paid then
            update public.tv_users set first_withdrawal_paid = true, updated_at = now() where user_id = v_user.user_id;
            select * into v_ref from public.tv_referrals where referred_uid = v_user.user_id for update;
            if found and not v_ref.bonus_credited and v_ref.referrer_id <> v_user.user_id then
                select coalesce(referral_bonus, 50) into v_ref_bonus from public.tv_app_config where id = 'settings';
                v_ref_bonus := coalesce(v_ref_bonus, 50);

                update public.tv_referrals
                set status = 'eligible', bonus_amount = v_ref_bonus, bonus_credited = true, updated_at = now()
                where referred_uid = v_user.user_id;

                update public.tv_wallets
                set main_balance = main_balance + v_ref_bonus,
                    referral_earnings = referral_earnings + v_ref_bonus,
                    updated_at = now()
                where user_id = v_ref.referrer_id;

                insert into public.tv_transactions (id, user_id, type, amount, title, status, reference_id)
                values ('ref_' || v_user.user_id, v_ref.referrer_id, 'referral_bonus', v_ref_bonus, 'Referral Bonus (' || coalesce(nullif(v_wd.user_name, ''), 'Friend') || ')', 'completed', v_user.user_id);

                insert into public.tv_referral_rewards (id, referrer_id, referred_uid, referred_name, bonus_amount, withdrawal_id, status)
                values ('ref_' || v_user.user_id, v_ref.referrer_id, v_user.user_id, coalesce(nullif(v_wd.user_name, ''), 'Friend'), v_ref_bonus, v_wd.id, 'credited');

                insert into public.tv_notifications (id, user_id, title, message, type)
                values ('ref_' || v_user.user_id, v_ref.referrer_id, 'Referral Bonus Received', '৳' || floor(v_ref_bonus)::text || ' added after your friend''s first withdrawal.', 'referral_bonus');
            end if;
        end if;
    end if;

    insert into public.tv_notifications (id, user_id, title, message, type)
    values (
        'wd_' || v_wd.id || '_' || v_safe,
        v_wd.user_id,
        'Withdrawal ' || initcap(v_safe),
        case when v_safe = 'paid' then '৳' || floor(v_wd.amount)::text || ' paid via Nagad.'
             else left('Withdrawal ৳' || floor(v_wd.amount)::text || ' marked ' || v_safe || '. ' || v_note, 500) end,
        'withdrawal_' || v_safe
    );

    perform public.tv_log_admin(v_admin.user_id, 'withdrawal_' || v_safe, 'withdrawals/' || v_wd.id, '৳' || floor(v_wd.amount)::text);
    return jsonb_build_object('ok', true);
end;
$$;

create or replace function public.tv_admin_save_announcement(
    p_token text, p_id text, p_title text, p_message text, p_active boolean
)
returns jsonb
language plpgsql
security definer
set search_path = public, extensions
as $$
declare
    v_admin public.tv_users;
    v_id text := coalesce(nullif(trim(p_id), ''), 'ANN_' || upper(substr(replace(gen_random_uuid()::text, '-', ''), 1, 10)));
begin
    v_admin := public.tv_require_admin(p_token);
    insert into public.tv_announcements (id, title, message, active, created_by, updated_at)
    values (v_id, left(trim(p_title), 100), left(trim(p_message), 500), coalesce(p_active, true), v_admin.user_id, now())
    on conflict (id) do update set
        title = excluded.title, message = excluded.message, active = excluded.active, updated_at = now();
    perform public.tv_log_admin(v_admin.user_id, 'save_announcement', 'announcements/' || v_id, 'active=' || coalesce(p_active, true)::text);
    return jsonb_build_object('id', v_id);
end;
$$;

create or replace function public.tv_admin_toggle_announcement(p_token text, p_id text, p_active boolean)
returns jsonb
language plpgsql
security definer
set search_path = public, extensions
as $$
declare
    v_admin public.tv_users;
begin
    v_admin := public.tv_require_admin(p_token);
    update public.tv_announcements set active = coalesce(p_active, false), updated_at = now() where id = p_id;
    perform public.tv_log_admin(v_admin.user_id, 'toggle_announcement', 'announcements/' || p_id, 'active=' || coalesce(p_active, false)::text);
    return jsonb_build_object('ok', true);
end;
$$;

create or replace function public.tv_admin_send_notification(
    p_token text, p_target_user_id text, p_title text, p_message text
)
returns jsonb
language plpgsql
security definer
set search_path = public, extensions
as $$
declare
    v_admin public.tv_users;
    v_id text := 'NOTIF_' || upper(substr(replace(gen_random_uuid()::text, '-', ''), 1, 10));
begin
    v_admin := public.tv_require_admin(p_token);
    if length(trim(coalesce(p_message, ''))) < 2 then
        raise exception 'Enter a notification message.';
    end if;
    insert into public.tv_notifications (id, user_id, title, message, type)
    values (v_id, trim(p_target_user_id), left(coalesce(nullif(trim(p_title), ''), 'Admin Notice'), 120), left(trim(p_message), 500), 'admin_notice');
    perform public.tv_log_admin(v_admin.user_id, 'send_notification', 'notifications/' || v_id, 'To=' || trim(p_target_user_id));
    return jsonb_build_object('id', v_id);
end;
$$;

create or replace function public.tv_admin_update_config(
    p_token text,
    p_welcome_bonus double precision,
    p_referral_bonus double precision,
    p_sms_reward_rate double precision,
    p_min_withdrawal double precision,
    p_apk_version text,
    p_apk_size text,
    p_apk_download_url text,
    p_apk_sha256 text,
    p_apk_release_notes text,
    p_lifetime_share_enabled boolean,
    p_whatsapp_task_reward double precision
)
returns jsonb
language plpgsql
security definer
set search_path = public, extensions
as $$
declare
    v_admin public.tv_users;
begin
    v_admin := public.tv_require_admin(p_token);
    update public.tv_app_config set
        welcome_bonus = least(greatest(coalesce(p_welcome_bonus, 100), 0), 5000),
        referral_bonus = least(greatest(coalesce(p_referral_bonus, 50), 0), 5000),
        sms_reward_rate = least(greatest(coalesce(p_sms_reward_rate, 2), 0), 100),
        min_withdrawal = least(greatest(coalesce(p_min_withdrawal, 250), 1), 100000),
        apk_version = left(coalesce(nullif(trim(p_apk_version), ''), '1.0.0'), 40),
        apk_size = left(coalesce(nullif(trim(p_apk_size), ''), '20.5 MB'), 40),
        apk_download_url = left(trim(coalesce(p_apk_download_url, '')), 500),
        apk_sha256 = left(trim(coalesce(p_apk_sha256, '')), 128),
        apk_release_notes = left(trim(coalesce(p_apk_release_notes, '')), 1000),
        lifetime_share_enabled = coalesce(p_lifetime_share_enabled, false),
        whatsapp_task_reward = least(greatest(coalesce(p_whatsapp_task_reward, 200), 0), 10000),
        updated_at = now()
    where id = 'settings';
    perform public.tv_log_admin(v_admin.user_id, 'update_config', 'app_config/settings', 'Updated app config');
    return jsonb_build_object('ok', true);
end;
$$;

create or replace function public.tv_admin_update_whatsapp(
    p_token text, p_request_id text, p_status text, p_admin_note text
)
returns jsonb
language plpgsql
security definer
set search_path = public, extensions
as $$
declare
    v_admin public.tv_users;
    v_req public.tv_whatsapp_requests;
    v_safe text := lower(coalesce(p_status, ''));
    v_note text := left(trim(coalesce(p_admin_note, '')), 500);
    v_summary text;
    v_reward double precision := 0;
    v_paid_now boolean := false;
    v_tx_id text;
begin
    v_admin := public.tv_require_admin(p_token);
    select * into v_req from public.tv_whatsapp_requests where request_id = p_request_id for update;
    if not found then
        raise exception 'WhatsApp request not found.';
    end if;
    v_summary := case
        when v_safe = 'active' then 'active'
        when v_safe in ('waiting_for_connection', 'pending_approval', 'code_available') then 'pending_auth'
        else 'disconnected'
    end;
    update public.tv_whatsapp_requests
    set request_status = v_safe,
        verified_connection_status = case when v_safe = 'active' then 'active' when v_safe = 'pending_approval' then 'unverified' else v_safe end,
        admin_note = v_note,
        updated_at = now()
    where request_id = v_req.request_id;
    update public.tv_users set whatsapp_status = v_summary, updated_at = now() where user_id = v_req.user_id;

    if v_safe = 'active' then
        v_tx_id := 'wa_reward_' || v_req.request_id;
        if not exists (select 1 from public.tv_transactions where id = v_tx_id) then
            select coalesce(whatsapp_task_reward, 200) into v_reward from public.tv_app_config where id = 'settings';
            v_reward := coalesce(v_reward, 200);
            if v_reward > 0 then
                update public.tv_wallets
                set main_balance = main_balance + v_reward,
                    task_earnings = task_earnings + v_reward,
                    updated_at = now()
                where user_id = v_req.user_id;
                insert into public.tv_transactions (id, user_id, type, amount, title, status, reference_id)
                values (v_tx_id, v_req.user_id, 'whatsapp_reward', v_reward, 'WhatsApp Linking Reward (' || v_req.whatsapp_number || ')', 'completed', v_req.request_id);
                v_paid_now := true;
            end if;
        end if;
        perform public.tv_auto_credit_daily_bonuses(v_req.user_id);
    end if;

    insert into public.tv_notifications (id, user_id, title, message, type)
    values (
        'wa_' || v_req.request_id || '_' || v_safe || '_' || floor(extract(epoch from now()))::text,
        v_req.user_id,
        case when v_paid_now then 'WhatsApp Approved & Reward Added' else 'WhatsApp Status: ' || replace(v_safe, '_', ' ') end,
        case when v_paid_now then 'Your WhatsApp ' || v_req.whatsapp_number || ' is linked! ৳' || floor(v_reward)::text || ' added to your balance.'
             else trim('Your WhatsApp request for ' || v_req.whatsapp_number || ' was updated. ' || v_note) end,
        'whatsapp_' || v_safe
    );
    perform public.tv_log_admin(v_admin.user_id, 'whatsapp_' || v_safe, 'whatsapp/' || v_req.request_id, 'Number=' || v_req.whatsapp_number || case when v_paid_now then ', Reward=৳' || floor(v_reward)::text else '' end);
    return jsonb_build_object('ok', true, 'reward_paid', v_paid_now, 'reward_amount', v_reward);
end;
$$;

create or replace function public.tv_admin_reset_user_password(
    p_token text, p_target_user_id text, p_new_password text
)
returns jsonb
language plpgsql
security definer
set search_path = public, extensions
as $$
declare
    v_admin public.tv_users;
begin
    v_admin := public.tv_require_admin(p_token);
    if length(coalesce(p_new_password, '')) < 6 then
        raise exception 'New password must be at least 6 characters.';
    end if;
    update public.tv_users
    set password_hash = crypt(p_new_password, gen_salt('bf')), updated_at = now()
    where user_id = p_target_user_id;
    delete from public.tv_sessions where user_id = p_target_user_id;
    perform public.tv_log_admin(v_admin.user_id, 'reset_password', 'users/' || p_target_user_id, 'Admin reset user password');
    return jsonb_build_object('ok', true);
end;
$$;

-- Grant execute permissions ONLY on public RPC entrypoints
grant execute on function public.tv_has_admin() to anon, authenticated;
grant execute on function public.tv_register_user(text, text, text, text, boolean) to anon, authenticated;
grant execute on function public.tv_login_user(text, text) to anon, authenticated;
grant execute on function public.tv_logout(text) to anon, authenticated;
grant execute on function public.tv_verify_password(text, text) to anon, authenticated;
grant execute on function public.tv_change_password(text, text, text) to anon, authenticated;
grant execute on function public.tv_get_dashboard(text) to anon, authenticated;
grant execute on function public.tv_update_profile_name(text, text) to anon, authenticated;
grant execute on function public.tv_submit_task(text, text, text) to anon, authenticated;
grant execute on function public.tv_submit_sms(text, text, int, int, text, boolean) to anon, authenticated;
grant execute on function public.tv_request_withdrawal(text, text, text, double precision) to anon, authenticated;
grant execute on function public.tv_submit_whatsapp_request(text, text, text) to anon, authenticated;
grant execute on function public.tv_disconnect_whatsapp(text) to anon, authenticated;
grant execute on function public.tv_mark_notification_read(text, text) to anon, authenticated;
grant execute on function public.tv_mark_all_notifications_read(text) to anon, authenticated;
grant execute on function public.tv_admin_get_overview(text) to anon, authenticated;
grant execute on function public.tv_admin_set_user_status(text, text, text) to anon, authenticated;
grant execute on function public.tv_admin_save_task(text, text, text, text, text, double precision, text, boolean) to anon, authenticated;
grant execute on function public.tv_admin_delete_task(text, text) to anon, authenticated;
grant execute on function public.tv_admin_review_submission(text, text, text, double precision, text) to anon, authenticated;
grant execute on function public.tv_admin_review_sms(text, text, text, bigint, text) to anon, authenticated;
grant execute on function public.tv_admin_process_withdrawal(text, text, text, text, text) to anon, authenticated;
grant execute on function public.tv_admin_save_announcement(text, text, text, text, boolean) to anon, authenticated;
grant execute on function public.tv_admin_toggle_announcement(text, text, boolean) to anon, authenticated;
grant execute on function public.tv_admin_send_notification(text, text, text, text) to anon, authenticated;
grant execute on function public.tv_admin_update_config(text, double precision, double precision, double precision, double precision, text, text, text, text, text, boolean, double precision) to anon, authenticated;
grant execute on function public.tv_admin_update_whatsapp(text, text, text, text) to anon, authenticated;
grant execute on function public.tv_admin_reset_user_password(text, text, text) to anon, authenticated;
