---
name: android-storage-media-access
description: "Use when reading, picking, or saving user photos, videos, audio, and documents on Android, including the Photo Picker, MediaStore, scoped storage rules, and the Storage Access Framework."
category: development
risk: medium
source: community
date_added: "2026-12-07"
metadata:
  triggers:
    - "@storage"
    - "photo-picker"
    - "mediastore"
    - "scoped-storage"
    - "storage-access-framework"
---

# Android Storage and Media Access Excellence 🗂️

Patterns for user files on Android under scoped storage. Pick media with the Photo Picker, which needs no permission. Save and query shared media through `MediaStore` URIs. Ask for broad media access only when the feature truly needs the whole library.

## ⚡ When to Use

- **Picking media**: Letting the user choose photos or videos for an upload or profile.
- **Saving media**: Writing a photo, video, or document the user should see in other apps.
- **Library access**: Showing a gallery or scanning the user's media.
- **Documents**: Opening or creating a file the user chooses.

## 🏗️ Core Rules / Pillars

### 1. Pick with the Photo Picker

- **Pattern**: Use `ActivityResultContracts.PickVisualMedia` for one item or `PickMultipleVisualMedia` for several. The picker needs no storage permission, and it returns temporary read access to the chosen items.
- **Anti-Pattern**: NEVER request `READ_MEDIA_IMAGES` or `READ_EXTERNAL_STORAGE` just so the user can choose a photo.
- **Implementation**:
  ```kotlin
  val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      uri?.let(onPhotoPicked)
  }

  Button(onClick = {
      picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
  }) { Text("Choose photo") }
  ```
- **Guiderail**: Copy the bytes you need when you receive the URI. Photo Picker access is temporary by default, so don't store the URI for later use unless you persist it (see the Traps below).

### 2. Permissions Only for Whole-Library Access

- **Pattern**: Request the narrowest media permission for your use case. Use `READ_MEDIA_IMAGES`, `READ_MEDIA_VIDEO`, or `READ_MEDIA_AUDIO` (Android 13+) only when you must query the whole library. On Android 14 and later, handle `READ_MEDIA_VISUAL_USER_SELECTED` for partial access.
- **Anti-Pattern**: NEVER request broad media permissions as a default. Play reviews the justification for each one.

### 3. Query with MediaStore

- **Pattern**: Query `MediaStore.Images.Media.EXTERNAL_CONTENT_URI` with a projection, and build item URIs with `ContentUris.withAppendedId`.
- **Anti-Pattern**: NEVER build file paths from `MediaStore.Images.Media.DATA`. It is deprecated and often null for new files on Android 10+.

### 4. Save with MediaStore

- **Pattern**: Insert a row with `IS_PENDING = 1`, write the bytes, then clear `IS_PENDING` so other apps see a finished file. Use `RELATIVE_PATH` to pick the folder.
- **Implementation**:
  ```kotlin
  val values = ContentValues().apply {
      put(MediaStore.Images.Media.DISPLAY_NAME, "photo.jpg")
      put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
      put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/MyApp")
      put(MediaStore.Images.Media.IS_PENDING, 1)
  }
  val resolver = context.contentResolver
  val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
      ?: error("insert failed")
  resolver.openOutputStream(uri)?.use { output -> /* write the bytes */ }

  values.clear()
  values.put(MediaStore.Images.Media.IS_PENDING, 0)
  resolver.update(uri, values, null, null)
  ```
- **Guiderail**: Delete the row if the write fails, so no half-written entries are left behind.

### 5. Change Media You Don't Own

- **Pattern**: To modify or delete media that another app saved, ask the user through `MediaStore.createWriteRequest` or `MediaStore.createDeleteRequest`. The system shows the confirmation.
- **Anti-Pattern**: NEVER try to write to another app's files directly. It fails under scoped storage.

### 6. Documents with the Storage Access Framework

- **Pattern**: Use `ActivityResultContracts.OpenDocument` to read and `CreateDocument` to save a file the user chooses. Take a persistable permission only when you need access after a restart.
- **Implementation**:
  ```kotlin
  contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
  ```
- **Guiderail**: Keep the persisted URI list short. Release any URI you no longer use with `releasePersistableUriPermission`.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: `Environment.getExternalStorageDirectory()` and `requestLegacyExternalStorage` belong to old storage models. Don't use them for new code.
- **Trap**: `WRITE_EXTERNAL_STORAGE` has no effect for your own media on Android 10 and later. Use `MediaStore` inserts.
- **Trap**: Photo Picker URIs are temporary. A URI that worked in the picker callback can fail later.
- **Trap**: `takePersistableUriPermission` works with URIs from the Storage Access Framework (`OpenDocument` or `OpenDocumentTree`) and with Photo Picker media URIs. Picker grants are temporary by default. A persisted picker grant is capped at 5,000 media grants per app, and if the grant is lost, request the URI again.

## 🧪 Verification

- Test on Android 14 or later, with the user granting partial media access, and confirm your query handles the reduced set.
- Test the Photo Picker flow on a device with Play services and on an emulator.
- If `minSdk` is below 29, test saves on an older device, because the insert and `IS_PENDING` path differs there.

## 🔗 Related Resources

- [Photo Picker](https://developer.android.com/training/data-storage/shared/photopicker)
- [Scoped storage](https://developer.android.com/training/data-storage/shared/media)
- [Media and Image Expert Skill](../android-media-and-image-expert/SKILL.md)
- [Security Hardened Skill](../android-security-hardened/SKILL.md)
