Push calendar_widget local main to GitHub. Do not commit, amend, rebase, reset, or change any files. Do not create tags. Do not force-push. Do not change repository visibility or any GitHub settings.

Working directory: /home/zyin/dev/calendar_widget
Remote must remain: git@github.com:yzard/calendar_widget.git (SSH).

Confirmed local state (do not change it):
- HEAD is 22be1e25a1a3def54f7b88f5649e4d0fdc6d939e (“Tighten the month grid and match split agenda typography”)
- Working tree is clean, on branch main
- origin/main is 9157d94abd0d6fb10edb04947dddcc444e681a8c
- Local main is exactly one commit ahead of origin/main
- .work/ is gitignored and not tracked; do not add it

Do only this:
1. Re-check the facts above. If HEAD, cleanliness, or origin/main differ, stop and report. Do not push.
2. Push local main to origin main over SSH as a fast-forward only:
     git push origin main
   No --force, no --force-with-lease, no tags, no other branches, no other remotes.
3. Verify with:
     git ls-remote origin refs/heads/main
   The remote main SHA must equal 22be1e25a1a3def54f7b88f5649e4d0fdc6d939e.
4. Print: repo URL, remote branch, pushed commit full hash, whether it was a fast-forward, and git ls-remote output. If anything failed, report the exact error and do not retry with force.

Previous successful pushes used SSH as the yzard account. Do not use gh if SSH works.
