import subprocess as sp, tempfile, os, shutil, zipfile
from pathlib import Path
base=Path(__file__).resolve().parent
root=base.parent
with zipfile.ZipFile(root/'build/HandleOnly_v0.5.2.apk') as apk:
    assert not apk.testzip()
    assert apk.read('assets/handle.sh')==(root/'assets/handle.sh').read_bytes()
    script=apk.read('assets/handle.sh').decode()
    assert 'enable-exclusive --user 0 --category' in script and '0x05' not in script
with tempfile.TemporaryDirectory() as temp:
    p=Path(temp)
    sp.run(['java','-m','jdk.compiler/com.sun.tools.javac.Main','-d',temp,str(root/'src/cn/handleonly/xperia/RootTask.java'), str(base/'Probe.java')],check=True)
    shutil.copy(base/'fake-command',p/'fake')
    (p/'fake').chmod(0o700)
    for tool in ['id','cmd','am','settings','sleep','app_process','su','getprop']:(p/tool).symlink_to(p/'fake')
    for shell in [os.environ.get('MKSH','mksh'),'dash']:
        sh=shutil.which(shell)
        assert sh and Path(sh).exists(),shell
        def case(name,action='hide',rc=0,sc='',start=0,finish=2,before=2,after=2,env={},out='',lock=False,style='auto',dp=16,has=False,end=False):
            with tempfile.TemporaryDirectory() as d:
                wd=Path(d)
                src=script.replace('PATH=/system/bin:/system/xbin',f'PATH={p}:/usr/bin:/bin').replace('/data/local/tmp/.xqct72-handle03-running',d+'/.lock')
                src=src.replace('/system/bin/app_process ', 'app_process ')
                (wd/'base.apk').touch()
                if has:
                    (wd/'XQCT72Inset05').write_text("x")
                    (wd/'number').write_text(str(dp))
                (wd/'handle.sh').write_text(src)
                if lock:(wd/'.lock').mkdir()
                (wd/'nav').write_text(str(before))
                for k in ['Light','Dark'][:start]:(wd/('XQCT72Handle02'+k)).write_text('x')
                r=sp.run(['java','-cp',temp,'cn.handleonly.xperia.Probe',action.upper(),style,str(dp)],cwd=d,capture_output=True,text=True,timeout=12,env=dict(os.environ,SC=sc,TESTSH=sh,PATH=f"{p}:/usr/bin:/bin",**env))
                count=sum(f.read_text().strip()=='x' for f in wd.glob('XQCT72Handle02*'))
                assert r.returncode==rc and out in r.stdout and count==finish and (wd/'nav').read_text().strip()==str(after) and (wd/'.lock').exists()==lock,(name,count,r)
                log=(wd/'log').read_text() if (wd/'log').exists() else ''
                if name in ['known','variant','restore','repeat']:assert 'enable-exclusive --user 0 --category com.android.internal.systemui.navbar.threebutton' in log
                if name in ['locked','unknown','manual','manualrestore','wrongapi','noroot','read','mode','missing','wronguser','refused']:assert 'enable-exclusive' not in log
                if name=='repeat':assert 'fabricate' not in log
                if name=='variant':assert 'gestural_narrow_back' in log
                h=wd/'XQCT72Inset05'
                assert (h.exists() and h.read_text().strip()=='x')==end,(r,name)
                if action in ['preview','reset','apply']:assert 'enable-exclusive' not in log
                print(Path(sh).name,name,'PASS',flush=True)
        case('known',out='完成 •')
        case('variant',env={'SUFFIX':'_narrow_back'})
        case('unknown',env={'SUFFIX':'_other'},rc=3,out='MANUAL')
        case('missing',sc='missing',rc=3,out='MANUAL')
        case('read','status',start=2,out='hidden')
        case('read','status',finish=0,out='stock')
        case('other-device',env={'MODEL':'Other'})
        case('other-build',env={'BUILD':'Other firmware'})
        case('wrongapi',env={'SDK':'35'},rc=1,finish=0)
        case('wronguser',env={'USR':'10'},rc=1,finish=0)
        case('mode',before=0,after=0,rc=1,finish=0)
        case('restore','show',start=2,finish=0,out='完成 •')
        case('restore3','show',start=2,finish=0,before=0,after=0,rc=3)
        case('repeat',start=2,out='仅刷新')
        case('partial',sc='partial',rc=1,finish=0,out='已撤销')
        case('ignored',sc='ignored',rc=1,finish=0,out='已撤销')
        case('interrupted',sc='interrupt',rc=130,out='操作中断')
        case('retry',sc='retry',out='完成 •')
        case('stranded',sc='stranded',rc=2,after=0,out='NAV_UNVERIFIED')
        case('notconfirmed',sc='noop',rc=3,out='MANUAL')
        case('denied',sc='denied',rc=3,out='MANUAL')
        case('locked',lock=True,rc=1,finish=0)
        case('oldpartial','show',start=1,finish=0)
        case('noroot',env={'TEST_UID':'10003'},rc=1,finish=0)
        case('refused',sc='refused',rc=9,finish=0)
        case('manual',style='manual',rc=3,out='MANUAL')
        case('manualrestore','show',style='manual',rc=3,start=2,finish=0,out='MANUAL')

        case('preview','preview',finish=0,out='HEIGHT_TRIAL_OK')
        case('zero','preview',dp=0,start=2,out='HEIGHT_TRIAL_OK')
        case('max','apply',dp=23,finish=0,end=True,out='HEIGHT_SET 23')
        case('applied','apply',start=2,end=True,out='HEIGHT_SET 16')
        case('reset','reset',start=2,has=True,out='HEIGHT_OFF')
        case('reset-noop','reset',finish=0,out='HEIGHT_OFF')
        case('conflict','hide',rc=1,finish=0,has=True,end=True,out='请先恢复默认高度')
        case('existing','apply',rc=1,finish=0,has=True,end=True)
        case('unknown-dp','preview',sc='other_height',rc=1,finish=0)
        case('land-mismatch','preview',sc='miss_land',rc=1,finish=0,out='HEIGHT_OFF')
        case('touch-changed','apply',sc='bad_touch',rc=1,finish=0,out='HEIGHT_OFF')
        case('no-interface','preview',sc='unsupported',rc=1,finish=0)
        case('interrupted-preview','preview',sc='h_interrupt',rc=130,finish=0,out='HEIGHT_OFF')
        case('stuck-preview','preview',sc='stuck',rc=2,finish=0,end=True,out='HEIGHT_UNVERIFIED')
        case('current-values','status',has=True,end=True,finish=0,out='HEIGHT_ACTIVE')
