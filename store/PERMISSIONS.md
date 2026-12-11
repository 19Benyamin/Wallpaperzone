# Permissions

| Permission | Why | Notes |
|---|---|---|
| `android.permission.SET_WALLPAPER` | Apply the chosen image to home/lock screen | Normal permission, granted at install |
| `android.permission.WRITE_EXTERNAL_STORAGE` (`maxSdkVersion=28`) | Save downloads into Pictures/WallpaperZone on Android 9 and older | Requested at runtime only when you tap Download on those versions. Android 10+ uses MediaStore and needs no permission |
| `android.permission.BIND_WALLPAPER` (on the live-wallpaper services) | Required by Android so only the system can bind the services | Not a user permission |

Not requested: internet, location, contacts, camera, microphone, notifications, wake lock, foreground services.
Feature declared optional: `android.software.live_wallpaper`.
Sharing uses a `FileProvider` limited to the app's cache/shared folder.
