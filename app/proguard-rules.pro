# Keep-Regeln für R8 im Release-Build (T52).
#
# kotlinx.serialization (Export/Import, typsichere Routen), Room und Hilt bringen ihre Consumer-Regeln selbst mit.
# Geprüft am 28.11.2026 mit dem minifizierten Build (benchmarkRelease) auf dem Emulator: Onboarding, Startseite,
# Lese-Ansicht, Einstellungen, Lizenzen, Datenschutz, Export und Import laufen ohne eigene Regeln.
#
# Ressourcen, die nur über den Namen geladen werden, hält res/raw/keep.xml (AboutLibraries).
