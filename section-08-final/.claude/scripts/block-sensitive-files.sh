#!/bin/bash
# PreToolUse hook: block edits to sensitive files
# Exit 0 = allow, Exit 2 = block with message

FILE_PATH="$1"

# Block patterns: .env files, production config, secrets/credentials directories
if echo "$FILE_PATH" | grep -qE '(^|/)\.env($|\.)' || \
   echo "$FILE_PATH" | grep -qE 'application-prod\.(yml|properties)$' || \
   echo "$FILE_PATH" | grep -qE '(^|/)(secrets|credentials)/' ; then
    echo "BLOCKED: Cannot edit production/secret files. Edit these manually."
    exit 2
fi

exit 0
