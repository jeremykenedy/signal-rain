# Architecture

Signal Rain uses an Android `GLSurfaceView` and an OpenGL ES 2.0 fragment shader. The preview and DreamService share the same renderer. A full-screen triangle strip supplies the surface. Elapsed monotonic time drives the scene, without recorded video or downloaded media.

Signal Rain builds a glyph texture atlas from the device monospace font once per GL context. Four possible planes have separate scale, stream offsets and depth brightness. Each column has independent speed, lifetime and changing glyphs. The fragment shader combines the glyph texture, light at the head and fading trails, and optional camera parallax.

`RenderOptions` supplies the additional settings values to both the native menu and settings provider. Existing option resolvers retain original preference keys. GPU surface width and frame rate have explicit bounds. A GL context can be restored after a pause. The view pauses its render thread when the preview or dream stops.

The installer runs separately from the app. The Android runtime has no network permission or third-party runtime dependencies. The bundled shader and generated glyph atlas are local.
