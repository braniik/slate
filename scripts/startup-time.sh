#!/bin/sh
set -eu

pkg=com.braniik.slate
runs=${1:-10}
cold=""

# Slate must be off screen when it is killed, or Android restarts home at once and the
# next launch is warm. The system settings are just somewhere else to be.
leave() { adb shell am start -W -a android.settings.SETTINGS >/dev/null; }

leave
for run in $(seq "$runs"); do
	adb shell am force-stop "$pkg"
	adb logcat -c

	state=$(adb shell am start -W -n "$pkg/.MainActivity" | sed -n 's/^LaunchState: //p' | tr -d '\r')
	drawn=$(timeout 10 adb logcat | grep -m 1 "Fully drawn $pkg" | sed 's/.*: +//; s/[^0-9a-z].*//')
	leave

	if [ -z "$drawn" ]; then
		echo "$run $state none"
		continue
	fi

	# "1s234ms" -> 1234, "234ms" -> 234
	ms=$(echo "$drawn" | awk -F s '{ print NF == 3 ? $1 * 1000 + $2 : $1 + 0 }')
	echo "$run $state $ms"
	if [ "$state" = COLD ]; then cold="$cold $ms"; fi
done

echo "$cold" | tr ' ' '\n' | sort -n | awk '
    NF  { v[++n] = $1 }
    END { if (n) print "median " v[int((n + 1) / 2)] " ms over " n " cold runs"
          else   print "no cold runs, see the states above" }'
