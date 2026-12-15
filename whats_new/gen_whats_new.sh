#!/bin/bash
# Prints a draft of whats_new.txt from the GraphiumOS commits since a date or ref.
# Usage: gen_whats_new.sh 2026-11-22 > /tmp/draft.txt   (run from the source root)
# Then rewrite the bullets for users and copy them into whats_new.txt, keeping the
# "id:" line first: Settings shows the card again whenever the id changes.
since=${1:?usage: $0 <date-or-ref>}
echo "id: $(date +%F)"
for repo in frameworks/base packages/apps/Settings packages/modules/Permission \
        packages/providers/ContactsProvider packages/apps/G* packages/apps/Automation \
        packages/apps/Firewall packages/apps/BasicCallRecorder vendor/graphium; do
    [ -d "$repo/.git" ] || continue
    git -C "$repo" log --author=GraphiumOS --no-merges --since="$since" --format='- %s'
done | sort -u
