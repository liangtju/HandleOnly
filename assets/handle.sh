#!/system/bin/sh
# HandleOnly 0.5.1. MODE and STYLE are supplied by the app from a closed list.
say() { printf '%s\n' "$*"; }
stop() { say "STOP • $*" >&2; exit 1; }
op=${MODE:-status}
case "$op" in hide|show|status|preview|apply|reset) ;; *) stop '未知操作。' ;; esac
[ "$(id -u)" = 0 ] || stop '未获得 Root 权限。'
PATH=/system/bin:/system/xbin
export PATH
P=com.android.systemui
B=XQCT72Handle02Light
C=XQCT72Handle02Dark
F=com.android.shell
L=color/navigation_bar_home_handle_light_color
D=color/navigation_bar_home_handle_dark_color
N=com.android.internal.systemui.navbar
T=$N.threebutton
G=''
lock=/data/local/tmp/.xqct72-handle03-running
pendingNav=0
pendingColor=0
held=0
ov() { cmd overlay "$@" </dev/null; }
mode() { settings --user 0 get secure navigation_mode </dev/null; }
active() { printf '%s\n' "$1" | grep -Fqx "[x] $2"; }
inactive() { printf '%s\n' "$1" | grep -Fqx "[ ] $2"; }
readnav() {
  navbar=$(ov list --user 0 android) && [ -n "$navbar" ] || return 1
  m=$(mode) || return 1
}
readcolors() {
  items=$(ov list --user 0 "$P") && [ -n "$items" ] || return 1
  light=$(ov lookup --user 0 "$P" "$P:$L") || return 1
  dark=$(ov lookup --user 0 "$P" "$P:$D") || return 1
  state=other
  if active "$items" "$F:$B" && active "$items" "$F:$C" &&
     printf '%s\n' "$light/$dark" | grep -Eiq '^#0{1,8}/#0{1,8}$'; then
    state=hidden
  elif ! active "$items" "$F:$B" && ! active "$items" "$F:$C" &&
     printf '%s\n' "$light/$dark" | grep -Fiqx '#ebffffff/#99000000'; then
    state=stock
  fi
}
showcolors() { say "颜色状态 $state  浅色 $light  深色 $dark"; }
remove_colors() {
  for k in "$B" "$C"; do
    items=$(ov list --user 0 "$P") || return 1
    if active "$items" "$F:$k"; then ov disable --user 0 "$F:$k" || say "停用失败 $k"; fi
  done
  sleep 1
  readcolors && [ "$state" = stock ]
}
make_color() {
  ov fabricate --target "$P" --name "$1" "$P:$2" 0x1c 0x00000000 &&
    ov enable --user 0 "$F:$1"
}
# Check the actual active framework overlay AND the async secure mode signal.
wait_mode() {
  tries=0
  while [ "$tries" -lt 6 ]; do
    sleep 1
    if readnav && [ "$m" = "$1" ] && active "$navbar" "$2" && ! active "$navbar" "$3"; then return 0; fi
    tries=$((tries+1))
  done
  return 1
}
select_nav() { ov enable-exclusive --user 0 --category "$1"; }
back() {
  round=0
  while [ "$round" -lt 2 ]; do
    select_nav "$G" || say '返回手势命令报错，正在检查实际状态。'
    if wait_mode 2 "$G" "$T"; then pendingNav=0; return 0; fi
    round=$((round+1))
  done
  return 1
}
# Keep the display inset independent of the navigation window and gesture zone.
H=com.android.shell:XQCT72Inset05
pendingH=0
dim() {
  value=$(ov lookup --user 0 android "android:dimen/$1") || return 1
  value=${value##* -> }
  printf '%s\n' "$value"
}
heights() {
  port=$(dim navigation_bar_height) && land=$(dim navigation_bar_height_landscape) &&
  frame=$(dim navigation_bar_frame_height) && touch=$(dim navigation_bar_gesture_height) &&
  [ -n "$frame" ] && [ -n "$touch" ] || return 1
  say "HEIGHT portrait=$port landscape=$land frame=$frame gesture=$touch"
}
isdp() { printf '%s\n' "$1" | grep -Eq "^$2([.]0+)?(dip|dp)$"; }
reset_height() {
  statusH=$(ov list --user 0 android) && [ -n "$statusH" ] || return 1
  if active "$statusH" "$H"; then
    ov disable --user 0 "$H" || return 1
    sleep 2
  fi
  statusH=$(ov list --user 0 android) && [ -n "$statusH" ] && ! active "$statusH" "$H" || return 1
  heights || return 1
  pendingH=0
  say 'HEIGHT_OFF • 已确认本工具的高度覆盖停用。'
  if [ -n "$originalP" ]; then
    [ "$port" = "$originalP" ] && [ "$land" = "$originalL" ] &&
    [ "$frame" = "$originalF" ] && [ "$touch" = "$originalT" ] || return 1
  fi
  return 0
}
height_action() {
  if [ "$op" = reset ]; then
    reset_height || stop '高度停用未确认，请查看记录。'
    exit 0
  fi
  [ "$m" = 2 ] || stop '高度设置仅用于手势导航。'
  case "$DP" in [0-9]|1[0-9]|2[0-3]) ;; *) stop '目标高度无效。' ;; esac
  ! active "$navbar" "$H" || stop '请先恢复默认高度，再试用新高度。'
  heights || stop '无法读取底栏高度。'
  isdp "$port" 24 && isdp "$land" 24 || stop '横竖屏原始高度不是 24 dp，已停止。'
  originalP=$port; originalL=$land; originalF=$frame; originalT=$touch
  [ -n "$APK" ] && [ -r "$APK" ] || stop '无法读取应用安装包。'
  CLASSPATH="$APK" /system/bin/app_process /system/bin cn.handleonly.xperia.HeightTool "$DP" </dev/null || stop '固件未接受高度接口。隐藏和恢复小白条仍可使用。'
  pendingH=1
  ov enable --user 0 "$H" || stop '无法启用底栏高度。'
  sleep 2
  readnav && [ "$m" = 2 ] && active "$navbar" "$H" && heights &&
  isdp "$port" "$DP" && isdp "$land" "$DP" &&
  [ "$frame" = "$originalF" ] && [ "$touch" = "$originalT" ] || stop '高度或手势校验失败，正在撤销。'
  if [ "$op" = preview ]; then
    say "HEIGHT_PREVIEW $DP"
    sleep 20 || exit 1
    reset_height || stop '原高度未能确认，请点击恢复默认。'
    say 'HEIGHT_TRIAL_OK'
  else
    pendingH=0
    say "HEIGHT_SET $DP"
  fi
  exit 0
}

cleanup() {
  rc=$?
  trap - EXIT
  trap '' INT TERM HUP
  if [ "$pendingH" = 1 ]; then
    if ! reset_height; then say 'HEIGHT_UNVERIFIED • 请点恢复默认。'; rc=2; fi
  fi
  if [ "$pendingNav" = 1 ]; then
    say '操作中断，尝试恢复原手势导航…'
    if ! back; then
      say 'NAV_UNVERIFIED • 请在设置的“系统导航”中手动选回手势导航。'
      rc=2
    fi
  fi
  if [ "$pendingColor" = 1 ]; then
    if remove_colors; then say '已撤销本次未完成的颜色修改。'
    else say 'COLOR_UNVERIFIED • 请点恢复 并核对颜色。'; rc=2; fi
  fi
  if [ "$held" = 1 ]; then rmdir "$lock" || say '请检查运行锁。'; fi
  exit "$rc"
}
refresh() {
  if [ "$auto" != 1 ]; then return 1; fi
  [ "$(am get-current-user </dev/null)" = 0 ] && [ "$(mode)" = 2 ] || return 1
  say '正在刷新导航栏，请暂时不要操作手机…'
  pendingNav=1
  switched=0
  if select_nav "$T" && wait_mode 0 "$T" "$G"; then
    say '已确认三键导航，正在返回原手势导航…'
    switched=1
    sleep 2
  fi
  if ! back; then stop '未能确认手势导航，退出时将重试。'; fi
  [ "$switched" = 1 ] || return 1
  sleep 1
  readnav && [ "$m" = 2 ] && active "$navbar" "$G" && ! active "$navbar" "$T"
}
main() {
  model=$(getprop ro.product.model)
  build=$(getprop ro.build.display.id)
  sdk=$(getprop ro.build.version.sdk)
  user=$(am get-current-user </dev/null)
  say "HandleOnly 0.5 • $op • $model • $build • user=$user • uid=$(id -u)"
  if [ "$op" = status ]; then
    readnav || stop '导航状态读取失败。'
    say "navigation_mode=$m"
    heights || say '高度信息无法读取。'
    if active "$navbar" "$H"; then say 'HEIGHT_ACTIVE'; fi
    printf '%s\n' "$navbar" | grep -F "$N."
    readcolors || stop '颜色读取失败。'
    showcolors
    printf '%s\n' "$items" | grep -F "$F:XQCT72Handle02" || :
    exit 0
  fi
  [ "$(id -u)" = 0 ] && [ "$model" = XQ-CT72 ] && [ "$sdk" = 34 ] && [ "$user" = 0 ] || stop '请确认 Root、机型、Android 14 和主用户。'
  case "$build" in 64.2.F.2.233|64.2.F.2.233\ *) ;; *) stop '固件不匹配。' ;; esac
  trap cleanup EXIT
  trap 'exit 130' HUP INT TERM
  mkdir "$lock" || stop '已有操作在运行，或无法建立运行锁。请勿连续点击。'
  held=1
  readnav || stop '读取导航包失败。'
  case "$op" in preview|apply|reset) height_action ;; esac
  if active "$navbar" "$H"; then stop '请先恢复默认高度，再切换小白条。'; fi
  auto=0
  # Match the exact stock overlay in use, including a sensitivity variant.
  if [ "$m" = 2 ] && inactive "$navbar" "$T"; then
    G=$(printf '%s\n' "$navbar" | sed -n 's/^\[x\] \(com\.android\.internal\.systemui\.navbar\.gestural[a-zA-Z0-9_.]*\)$/\1/p')
    case "$G" in
      "$N.gestural"|"$N.gestural_narrow_back"|"$N.gestural_wide_back"|"$N.gestural_extra_wide_back") auto=1 ;;
    esac
  fi
  [ "$STYLE" = manual ] && auto=0
  say "navigation_mode=$m  gesture=$G  auto=$auto"
  if [ "$op" = hide ] && [ "$m" != 2 ]; then stop '请先在系统设置中选用手势导航。'; fi
  readcolors || stop '未能读取两项颜色。'
  showcolors
  case "$op" in
    hide)
      case "$state" in
        stock)
          pendingColor=1
          make_color "$B" "$L" && make_color "$C" "$D" || stop '创建或启用颜色覆盖失败。'
          sleep 1
          readcolors && [ "$state" = hidden ] || stop '透明色校验失败。'
          pendingColor=0 ;;
        hidden) say '已是透明色，仅刷新导航栏。' ;;
        *) stop '检测到非默认颜色或部分覆盖，请先点恢复 并确认状态。' ;;
      esac
      goal=hidden ;;
    show)
      remove_colors || stop '未确认原厂颜色，请点查询。'
      goal=stock ;;
  esac
  say "已核对目标颜色，准备刷新。"
  ok=0
  if refresh; then ok=1; fi
  readcolors && [ "$state" = "$goal" ] || stop '最终颜色与请求不符，请点查询。'
  showcolors
  if [ "$ok" != 1 ]; then
    if [ "$STYLE" = manual ]; then
      say 'MANUAL • 已修改颜色。请在系统设置中切至三键，再切回手势。'
      exit 3
    fi
    say 'MANUAL • 颜色已处理，自动刷新未确认。请在系统导航中手动切至三键再切回手势。'
    exit 3
  fi
  case "$goal" in
    hidden) say '完成 • 已设为透明并回到手势导航，请查看屏幕。' ;;
    stock) say '完成 • 已恢复原色并回到手势导航，请查看屏幕。' ;;
  esac
}
main
