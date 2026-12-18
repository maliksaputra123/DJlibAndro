# sumber: helper adb untuk video panduan
export MSYS_NO_PATHCONV=1
A="/c/Users/BAJAK-LAUT/AppData/Local/Android/Sdk/platform-tools/adb.exe -s 9XOJCIHAQGNBT8VW"
dump(){ $A shell uiautomator dump /sdcard/ui.xml >/dev/null; $A shell cat /sdcard/ui.xml | python -c "
import sys,re
for m in re.finditer(r'text=\"([^\"]*)\" resource-id=\"[^\"]*\" class=\"[^\"]*\" package=\"([^\"]*)\" content-desc=\"([^\"]*)\".*?bounds=\"([^\"]*)\"',sys.stdin.read()):
  if m.group(1) or m.group(3): print(m.group(1)[:60],'|',m.group(3)[:40],'|',m.group(4))"; }
tap(){ $A shell input tap $1 $2; }
S=C:/Users/BAJAK-LAUT/AppData/Local/Temp/claude/s/426961862247/scratchpad
shot(){ $A exec-out screencap -p > $S/p.png; python -c "from PIL import Image; Image.open('$S/p.png').resize((423,919)).save('$S/ps.png')"; }
OUT=C:/08_VIBECODE_PROJECT/djlibandro/00_PUSAT_PANDUAN/video/mentah
recstart(){ $A shell "screenrecord --size 720x1564 --bit-rate 8000000 --time-limit 175 /sdcard/rek_$1.mp4" & sleep 1.5; }
recstop(){ $A shell "pkill -INT screenrecord"; sleep 2; mkdir -p $OUT; $A pull /sdcard/rek_$1.mp4 $OUT/hp_$1.mp4 >/dev/null && $A shell rm /sdcard/rek_$1.mp4; ls -la $OUT/hp_$1.mp4; }
