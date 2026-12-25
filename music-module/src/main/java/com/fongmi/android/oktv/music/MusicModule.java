package com.fongmi.android.oktv.music;

import com.fongmi.vodplus.module.ModuleEntry;
import com.fongmi.vodplus.module.ModuleEnvironment;
import com.fongmi.vodplus.module.ModulePage;
import com.fongmi.vodplus.module.PageProvider;

/** MuseTV 自有音乐模块入口：自有包名/签名，首页仅入口，点歌直达播放层。 */
public final class MusicModule implements ModuleEntry, PageProvider {
    @Override public void attach(ModuleEnvironment environment) {}
    @Override public PageProvider pages() { return this; }
    @Override public String settingsRoute() { return "home"; }
    @Override public ModulePage create(String route, String instanceId) {
        return route != null && route.contains("openPlayer") ? new PlayerPage() : new HomePage();
    }
}
