#!/usr/bin/env bash
# Compila archivos Kotlin con cada kotlinc de SDKMAN y cuenta errores y avisos por versión: el registro de una
# migración por saltos (lección 20 · migration14). Solo para archivos que dependen de la stdlib.
#
#   scripts/migration-hops.sh <archivo.kt…>
#   VERSIONS="1.4.31 1.6.21 2.4.21" scripts/migration-hops.sh 20-legacy-kotlin14/src/main/kotlin/…/Quotes.kt
#   VERBOSE=1 scripts/migration-hops.sh …          # además, cada error y aviso (sin la ruta)
#
# Los kotlinc 1.4.x a 1.6.x no arrancan bien en JDK 21: se corren con el primer JDK 11 de SDKMAN (o JAVA11_HOME).
# Compila en una carpeta temporal; no deja nada en el repo.
set -euo pipefail
[[ $# -gt 0 ]] || { sed -n '2,9p' "$0" | sed 's/^# \{0,1\}//'; exit 2; }

sdk="${SDKMAN_DIR:-$HOME/.sdkman}/candidates"
versions="${VERSIONS:-1.4.31 1.5.31 1.6.21 1.7.21 1.9.22 2.0.21 2.1.21 2.4.21}"
java11="${JAVA11_HOME:-$(ls -d "$sdk"/java/11* 2>/dev/null | head -1)}"
out="$(mktemp -d)"; trap 'rm -rf "$out"' EXIT

printf "%-8s %7s %7s\n" versión errores avisos
for v in $versions; do
  kotlinc="$sdk/kotlin/$v/bin/kotlinc"
  [[ -x "$kotlinc" ]] || { printf "%-8s (no instalado)\n" "$v"; continue; }
  case "$v" in 1.[456].*) export JAVA_HOME="$java11" ;; *) unset JAVA_HOME ;; esac
  log="$out/$v.log"
  "$kotlinc" "$@" -d "$out/$v" >"$log" 2>&1 || true
  e=$(grep -cE '(^|: )error:' "$log" || true)
  w=$(grep -cE '(^|: )warning:' "$log" || true)
  printf "%-8s %7s %7s\n" "$v" "$e" "$w"
  if [[ -n "${VERBOSE:-}" ]]; then
    grep -E '(^|: )(error|warning):' "$log" | sed -E 's|^.*/([^/]+\.kt)|  \1|' | grep -v 'is deprecated and will be removed\|unknown option' || true
  fi
done
