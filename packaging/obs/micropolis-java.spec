#
# spec file for package micropolis-java
#
# The package of the Open Build Service for openSUSE Tumbleweed (CONTRIBUTING.md, releases). It installs the release
# JAR, because OBS builds without network. After a release, set Version by hand.

Name:           micropolis-java
Version:        3.12.0
Release:        0
Summary:        Open source city simulation based on the classic city-building game
License:        GPL-3.0-only
Group:          Amusements/Games/Strategy/Other
URL:            https://micropolis.daniel-heid.de
Source0:        https://github.com/dheid/micropolis/releases/download/v%{version}/micropolis-%{version}.jar
# the desktop entry, the metadata, the icons and the license
Source1:        https://github.com/dheid/micropolis/archive/refs/tags/v%{version}.tar.gz#/micropolis-%{version}.tar.gz
BuildRequires:  AppStream
BuildRequires:  desktop-file-utils
BuildRequires:  hicolor-icon-theme
# not headless, because the game opens windows; OpenJDK, because of the JVM options of the launcher
Requires:       java-openjdk >= 25
# a version, because rpmlint takes every "-theme" for branding, which must be required with one
Requires:       hicolor-icon-theme >= 0.17
# Skiko, the drawing library of Compose, is unpacked from the JAR at run time, so rpm cannot see what it links to
# (libEGL only on aarch64)
Requires:       libEGL.so.1()(64bit)
Requires:       libGL.so.1()(64bit)
Requires:       libX11.so.6()(64bit)
Requires:       libfontconfig.so.1()(64bit)
Requires:       libstdc++.so.6()(64bit)
# the Java runtime loads these for the windows and the sound
Requires:       libXext.so.6()(64bit)
Requires:       libXi.so.6()(64bit)
Requires:       libXrender.so.1()(64bit)
Requires:       libXtst.so.6()(64bit)
Requires:       libasound.so.2()(64bit)
Requires:       libfreetype.so.6()(64bit)
# Compose fails to start without any font ("Could not load font"), and Java depends on none
Requires:       dejavu-fonts
# the release RPM of this game (from 1.0 on; the C version is older) has the same metadata and icon files
Conflicts:      micropolis >= 1
BuildArch:      noarch
# the JAR holds the native libraries of Skiko for these architectures only
ExclusiveArch:  x86_64 aarch64

%description
Zone land, lay roads and power lines, balance the budget and keep your
citizens content while your town grows into a metropolis. Fire, flood,
earthquake, tornado and a very large lizard are all part of the job.

Micropolis is free software, continuing the Java version of the GPL release
of the classic city-building game.

%prep
%setup -q -T -b 1 -n micropolis-%{version}

%build

%install
source packaging/linux-metadata.sh
source packaging/jvm-options.sh
# the date of the release in the metadata: the files of the source archive have the time of its commit
SOURCE_DATE_EPOCH="$(stat -c %%Y packaging/description.txt)"
export SOURCE_DATE_EPOCH
share=%{buildroot}%{_datadir}
# the options of the other packages; the wrapper expands $HOME, so that the archive of loaded classes lands in
# the folder of the player
options="$(jvm_options '$HOME/.micropolis/micropolis.jsa' \
  | sed 's/^\(-XX:SharedArchiveFile=\)\(.*\)$/\1"\2"/' | tr '\n' ' ')"

install -Dm644 %{SOURCE0} "$share/java/%{name}/micropolis.jar"
install -d %{buildroot}%{_bindir}
cat > %{buildroot}%{_bindir}/%{name} <<END
#!/bin/sh
exec %{_bindir}/java $options-jar %{_datadir}/java/%{name}/micropolis.jar "\$@"
END
chmod 755 %{buildroot}%{_bindir}/%{name}

install -d "$share/applications" "$share/metainfo"
desktop_entry 'Open source city simulation' %{name} > "$share/applications/%{name}-Micropolis.desktop"
# unlike the other packages this one uses the Java of the system
metainfo %{name} %{version} | sed 's/ It includes its own Java runtime\.//' > "$share/metainfo/$component.metainfo.xml"
install -Dm644 packaging/icons/micropolis.png "$share/icons/hicolor/256x256/apps/$component.png"
install -Dm644 packaging/icons/micropolis.svg "$share/icons/hicolor/scalable/apps/$component.svg"

%check
desktop-file-validate %{buildroot}%{_datadir}/applications/%{name}-Micropolis.desktop
appstreamcli validate --no-net %{buildroot}%{_datadir}/metainfo/io.github.dheid.micropolis.metainfo.xml

%files
%license LICENSE
%{_bindir}/%{name}
%{_datadir}/java/%{name}/
%{_datadir}/applications/%{name}-Micropolis.desktop
%{_datadir}/metainfo/io.github.dheid.micropolis.metainfo.xml
%{_datadir}/icons/hicolor/256x256/apps/io.github.dheid.micropolis.png
%{_datadir}/icons/hicolor/scalable/apps/io.github.dheid.micropolis.svg

%changelog
* Sat Dec 26 2026 Daniel Heid <mail@daniel-heid.de>
- The changes of each release: https://github.com/dheid/micropolis/blob/main/CHANGELOG.md
