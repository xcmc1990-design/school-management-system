#!/usr/bin/env bash
# Sends real HTTP requests to the running program and checks the answers.
# Usage: src/test/api/check.sh http://localhost:8080/school
set -euo pipefail
base="$1"
body="$(mktemp)"

# check METHOD PATH EXPECTED_STATUS EXPECTED_TEXT [JSON]
check() {
    local options=(-sS -o "$body" -w '%{http_code}' -X "$1")
    if [ $# -ge 5 ]; then
        options+=(-H 'Content-Type: application/json' --data-raw "$5")
    fi
    local status
    status="$(curl "${options[@]}" "$base$2")"
    if [ "$status" != "$3" ] || [[ "$(cat "$body")" != *"$4"* ]]; then
        echo "FAILED: $1 $2 gave $status, expected $3 with: $4"
        cat "$body"
        exit 1
    fi
    echo "ok: $1 $2 -> $status"
}

created_id() {
    grep -oE '"id": [0-9]+' "$body" | head -1 | grep -oE '[0-9]+'
}

check GET / 200 'School Management System'
check GET /js/app.js 200 'request('
check GET /css/style.css 200 '.sidebar'
check GET /students 200 '"firstName"'
check GET /reports/ranking 200 '"average"'

check POST /teachers 201 '"subject": "Биология"' '{"firstName": "Sara", "lastName": "Omar", "subject": "Биология"}'
teacher="$(created_id)"
check POST /courses 201 '"enrolled": 0' "{\"title\": \"Biology\", \"teacherId\": $teacher, \"capacity\": 1}"
course="$(created_id)"
check POST /students 201 '"lastName": "Nur"' '{"firstName": "Asha", "lastName": "Nur", "gradeLevel": 10}'
student="$(created_id)"
check PUT "/students/$student" 200 '"gradeLevel": 11' '{"firstName": "Asha", "lastName": "Nur", "gradeLevel": 11}'
check GET "/students/$student" 200 '"gradeLevel": 11'
check POST /enrollments 201 '"student": "Asha Nur"' "{\"studentId\": $student, \"courseId\": $course}"
enrollment="$(created_id)"
check POST /marks 201 '"type": "EXAM"' "{\"enrollmentId\": $enrollment, \"type\": \"exam\", \"score\": 90}"
mark="$(created_id)"
check PUT "/marks/$mark" 200 '"score": 95' '{"type": "TEST", "score": 95}'
check GET "/reports/students/$student" 200 '"overallAverage": 95.0'

check GET /students/99999 404 'was not found'
check GET /students/abc 404 'must end with a number'
check POST /students 400 'gradeLevel' '{"firstName": "Asha", "lastName": "Nur", "gradeLevel": 99}'
check POST /students 400 'Invalid JSON' '{"firstName": '
check POST /students 415 'application/json'
check POST /enrollments 409 'already enrolled' "{\"studentId\": $student, \"courseId\": $course}"
check DELETE "/teachers/$teacher" 409 'still teaches'
check DELETE /students 405 'Add an id'
check PUT "/enrollments/$enrollment" 405 'cannot be changed' '{}'

check DELETE "/students/$student" 204 ''
check DELETE "/courses/$course" 204 ''
check DELETE "/teachers/$teacher" 204 ''
check GET "/marks/$mark" 404 'was not found'
echo "All API checks passed."
