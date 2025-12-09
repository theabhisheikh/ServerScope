Name:           serverscope
Version:        0.1.0
Release:        1%{?dist}
Summary:        ServerScope server and agent

License:        Proprietary
URL:            https://example.invalid/serverscope
Source0:        serverscope-%{version}.tar.gz

BuildArch:      noarch
Requires:       java-17-openjdk, postgresql-server

%description
ServerScope main server providing web UI and REST API.

%package agent
Summary:        ServerScope agent
Requires:       java-17-openjdk

%description agent
ServerScope agent that runs on each server and writes data into the central ServerScope database.

%prep
%setup -q -n serverscope-%{version}

%build
# JARs are built by Maven already; nothing to build here.

%install
rm -rf %{buildroot}
mkdir -p %{buildroot}/serverscope_mnt
cp -a serverscope_mnt/* %{buildroot}/serverscope_mnt/

# systemd units
mkdir -p %{buildroot}%{_unitdir}
cp systemd/serverscope-server.service %{buildroot}%{_unitdir}/
cp systemd/serverscope-agent.service  %{buildroot}%{_unitdir}/

%post
# main package post-install
if [ $1 -eq 1 ] ; then
    /bin/systemctl daemon-reload >/dev/null 2>&1 || :
fi

%postun
/bin/systemctl daemon-reload >/dev/null 2>&1 || :

%post agent
# agent subpackage post-install
if [ $1 -eq 1 ] ; then
    /bin/systemctl daemon-reload >/dev/null 2>&1 || :
fi

%postun agent
/bin/systemctl daemon-reload >/dev/null 2>&1 || :

%files
/serverscope_mnt/bin/serverscope-server.sh
/serverscope_mnt/bin/serverscope-db-init.sh
/serverscope_mnt/bin/serverscope-health.sh
/serverscope_mnt/backend/server/serverscope-server.jar
/serverscope_mnt/web
/serverscope_mnt/db
/serverscope_mnt/config/application-server.yml
%{_unitdir}/serverscope-server.service

%files agent
/serverscope_mnt/bin/serverscope-agent.sh
/serverscope_mnt/backend/agent/serverscope-agent.jar
/serverscope_mnt/config/application-agent.yml
%config(noreplace) /serverscope_mnt/config/app.env
%dir /serverscope_mnt/logs
%dir /serverscope_mnt/logs/web
%dir /serverscope_mnt/logs/agent
%dir /serverscope_mnt/logs/core
%dir /serverscope_mnt/reports
%{_unitdir}/serverscope-agent.service

%changelog
* Tue Dec 09 2025 ServerScope <support@example.invalid> - 0.1.0-1
- Add systemd units for server and agent
- Split config ownership so agent RPM can be installed on standalone servers
