#!/usr/bin/env bash
# Запускает тесты и выводит процент покрытия строк кода (instruction coverage).
# Использует JaCoCo (подключён в pom.xml).
#
# Использование:
#   ./coverage.sh            # запустить тесты + показать покрытие
#   ./coverage.sh --skip     # пропустить тесты (только пересчитать отчёт)

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPORT_CSV="$SCRIPT_DIR/target/site/jacoco/jacoco.csv"

# ── Запуск тестов ─────────────────────────────────────────────────────────────
if [[ "${1:-}" == "--skip" ]]; then
  echo "⏭  Тесты пропущены (--skip). Используется существующий отчёт."
else
  echo "🧪  Запуск тестов..."
  mvn -f "$SCRIPT_DIR/pom.xml" test -q
  echo ""
fi

# ── Чтение CSV-отчёта JaCoCo ──────────────────────────────────────────────────
if [[ ! -f "$REPORT_CSV" ]]; then
  echo "❌  Файл отчёта не найден: $REPORT_CSV"
  echo "   Убедитесь, что плагин jacoco-maven-plugin добавлен в pom.xml и тесты прошли успешно."
  exit 1
fi

# jacoco.csv: GROUP,PACKAGE,CLASS,INSTRUCTION_MISSED,INSTRUCTION_COVERED,...
# Суммируем INSTRUCTION_MISSED (col 4) и INSTRUCTION_COVERED (col 5) по всем строкам
read -r missed covered < <(
  tail -n +2 "$REPORT_CSV" | \
  awk -F',' '{ m += $4; c += $5 } END { print m, c }'
)

total=$((missed + covered))

if [[ "$total" -eq 0 ]]; then
  echo "⚠️  Нет данных о покрытии (total=0). Возможно, ни один класс не был покрыт."
  exit 1
fi

# Процент с двумя знаками после запятой
pct=$(awk "BEGIN { printf \"%.2f\", ($covered / $total) * 100 }")

echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
printf "  📊  Покрытие (instruction): %s%%\n" "$pct"
printf "      Покрыто строк:  %d / %d\n" "$covered" "$total"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "  HTML-отчёт: target/site/jacoco/index.html"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
