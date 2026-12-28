<div align="center">

# 🧩 DarkByte Patches

**Custom [Morphe](https://morphe.software) patches for unlocking features in Android apps.**

[![Add to Morphe Manager](https://img.shields.io/badge/Add%20to-Morphe%20Manager-2563EB?style=for-the-badge&logo=android&logoColor=white)](https://morphe.software/add-source?github=darkbyteprojects/darkbyte-patches)
[![GitHub Release](https://img.shields.io/github/v/release/darkbyteprojects/darkbyte-patches?include_prereleases&style=for-the-badge&color=16A34A)](https://github.com/darkbyteprojects/darkbyte-patches/releases)
[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-orange?style=for-the-badge)](LICENSE)

[Usage](#-usage) • [Patches](#-patches-list) • [Building](#-building-locally) • [Support](#-contributing--support) • [Disclaimer](#%EF%B8%8F-disclaimer)

</div>

---

## 🚀 Usage

1. Install **[Morphe Manager](https://morphe.software)** on your Android device.
2. Click the **Add to Morphe Manager** badge above, or manually add the patch source:
   ```text
   https://github.com/darkbyteprojects/darkbyte-patches
   ```
3. Download the matching APK/XAPK/APKM version from the links in the [Patches list](#-patches-list).
4. Select the downloaded app file and apply the desired patches inside Morphe Manager.

---

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.8.1-dev.1](https://github.com/darkbyteprojects/darkbyte-patches/releases/tag/v1.8.1-dev.1)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`dev`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**16 patches** across **6 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | Icon | App | Patches | Version | Package |
|---|---|---|---|---|---|
| 1 | <img src="https://publicmetadata.co.uk/in.cricketexchange.app.cricketexchange" width="24" height="24" alt=""> | [**CREX**](PATCHES.md#crex) | 2 | `26.12.05` | [`in.cricketexchange.app.cricketexchange`](https://play.google.com/store/apps/details?id=in.cricketexchange.app.cricketexchange) |
| 2 | <img src="https://publicmetadata.co.uk/com.ak.ta.dainikbhaskar.activity" width="24" height="24" alt=""> | [**Dainik Bhaskar**](PATCHES.md#dainik-bhaskar) | 3 | `17.4.0`, `17.5.0` | [`com.ak.ta.dainikbhaskar.activity`](https://play.google.com/store/apps/details?id=com.ak.ta.dainikbhaskar.activity) |
| 3 | <img src="https://publicmetadata.co.uk/com.ak.ta.divya.bhaskar.activity" width="24" height="24" alt=""> | [**Divya Bhaskar**](PATCHES.md#divya-bhaskar) | 4 | `17.4.0` | [`com.ak.ta.divya.bhaskar.activity`](https://play.google.com/store/apps/details?id=com.ak.ta.divya.bhaskar.activity) |
| 4 | <img src="https://publicmetadata.co.uk/com.roehl.habitkit" width="24" height="24" alt=""> | [**HabitKit**](PATCHES.md#habitkit) | 2 | `1.19.5` | [`com.roehl.habitkit`](https://play.google.com/store/apps/details?id=com.roehl.habitkit) |
| 5 | <img src="https://publicmetadata.co.uk/com.alokmandavgane.hinducalendar" width="24" height="24" alt=""> | [**Hindu Calendar**](PATCHES.md#hindu-calendar) | 1 | `9.4.0` | [`com.alokmandavgane.hinducalendar`](https://play.google.com/store/apps/details?id=com.alokmandavgane.hinducalendar) |
| 6 | <img src=".github/assets/samsung-capture-icon.png" width="24" height="24" alt=""> | [**Samsung Capture**](PATCHES.md#samsung-capture) | 4 | `6.2.12`, `6.2.44.29` | [`com.samsung.android.app.smartcapture`](https://play.google.com/store/apps/details?id=com.samsung.android.app.smartcapture) |
<!-- PATCHES_END -->

---

## 🛠️ Building locally

```bash
./gradlew buildAndroid
```

- The compiled patch bundle is output to `patches/build/libs/patches-*.mpp`.
- Apply the `.mpp` file using Morphe tools like any other patch bundle.

---

## 🤝 Support

| Action | Description | Link |
|---|---|---|
| ⭐ **Request a Patch** | Suggest a new app to be patched | [Open Feature Request](https://github.com/darkbyteprojects/darkbyte-patches/issues/new?template=feature_request.yml) |
| 🐞 **Report a Bug** | Report an issue with an existing patch | [Open Bug Report](https://github.com/darkbyteprojects/darkbyte-patches/issues/new?template=bug_report.yml) |

> [!NOTE]
> Not all apps can be patched. Server-side features (such as AI processing, cloud sync, and server-validated subscriptions) cannot be bypassed.

---

## ⚠️ Disclaimer

> [!WARNING]
> This project is provided for **educational and research purposes only**. The patches in this repository modify third-party applications and may violate the terms of service of those applications.
>
> - This project is **not affiliated** with any of the app developers listed above.
> - Use these patches **at your own risk**. The author is not responsible for any consequences.
> - If you are a developer or rights holder and believe this project infringes on your rights, please [submit a takedown request](https://github.com/darkbyteprojects/darkbyte-patches/issues/new/choose) and the relevant patches will be **promptly removed**.
> - Users are encouraged to **support developers** by purchasing legitimate subscriptions if they find the apps useful.

---

## 📜 License

This project is licensed under the **[GNU General Public License v3.0](LICENSE)**.
