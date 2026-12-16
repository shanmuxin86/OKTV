/*
 * Restored from upstream anchor FongMi/TV commit 0848ae16a1f99bc1360d285c23df3bfdf63567fe (2026-01-28, 5.1.6/516).
 * Upstream file: app/src/mobile/java/com/fongmi/android/tv/utils/DLNADevice.java
 * OKTV 5.1.6 standard branch: baseline is the 5.1.6 APK (com.fongmi.android.tv,
 * SHA256 76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17).
 * This file is the upstream 5.1.6 source verbatim, except for this header.
 * Known APK-vs-upstream differences are listed in RESTORE-5.1.6.md, not
 * silently patched here. Do NOT merge FongMi/TV 5.9.3 features into it.
 */
package com.fongmi.android.tv.utils;

import com.android.cast.dlna.dmc.DLNACastManager;
import com.fongmi.android.tv.bean.Device;

import java.util.LinkedHashSet;
import java.util.Set;

public class DLNADevice {

    private final Set<org.fourthline.cling.model.meta.Device<?, ?, ?>> devices;

    private static class Loader {
        static final DLNADevice INSTANCE = new DLNADevice();
    }

    public static DLNADevice get() {
        return Loader.INSTANCE;
    }

    private DLNADevice() {
        this.devices = new LinkedHashSet<>();
    }

    public Device add(org.fourthline.cling.model.meta.Device<?, ?, ?> item) {
        devices.add(item);
        return Device.get(item);
    }

    public Device remove(org.fourthline.cling.model.meta.Device<?, ?, ?> item) {
        devices.remove(item);
        return Device.get(item);
    }

    public void disconnect() {
        devices.forEach(DLNACastManager.INSTANCE::disconnectDevice);
        devices.clear();
    }

    public org.fourthline.cling.model.meta.Device<?, ?, ?> find(Device item) {
        return devices.stream().filter(d -> d.getIdentity().getUdn().getIdentifierString().equals(item.getUuid())).findFirst().orElse(null);
    }
}
