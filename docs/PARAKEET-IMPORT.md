# Parakeet model installation

The Parakeet TDT 0.6B v3 INT8 model is pinned to the original Sherpa-ONNX export revision ed5d745623472f97cfc2e6c2916ee248798fc5a8 (2026-11-07). The five expected sizes and SHA-256 digests remain unchanged. The VAD release URL remains protected by its pinned digest. Metadata reference: https://huggingface.co/dreambeltech/ailo-parakeet-tdt-sherpa-onnx ; upstream history: https://huggingface.co/csukuangfj/sherpa-onnx-nemo-parakeet-tdt-0.6b-v3-int8/commits/main .

Voice settings offer an Android document picker for all five files when the model is not installed. No extra storage permission, root, or APK modification is required to reinstall this same compatible model after the new APK is installed. Other model versions are rejected; support for new architectures or hashes still requires a trusted app update. Import stages files in app-private storage, limits size, verifies SHA-256, and publishes only the complete verified set. No archives are extracted.

Acceptance checklist (not yet executed):
- Download the pinned revision on Android and verify all five files.
- Import the correct five files in arbitrary order; verify recognition offline in Russian.
- Reject missing, duplicate, wrong-name, wrong-size and same-size wrong-hash files.
- Cancel mid-copy and confirm the incomplete prior download remains usable for retry.
- Insufficient space and storage-provider failure do not activate the model.
- Restart the launcher and confirm that the imported model remains available.
- Confirm OpenCode, Codex, Desktop Commander and the existing Supertonic voice work unchanged.

Do not uninstall the existing release to install this test APK until signing continuity and a backup have been verified.
