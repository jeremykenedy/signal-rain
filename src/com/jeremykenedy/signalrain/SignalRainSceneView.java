package com.jeremykenedy.signalrain;

import android.content.Context;
import android.content.SharedPreferences;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.os.SystemClock;
import android.preference.PreferenceManager;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.Random;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

final class SignalRainSceneView extends GLSurfaceView implements GLSurfaceView.Renderer {
  private final FloatBuffer quad =
      ByteBuffer.allocateDirect(32).order(ByteOrder.nativeOrder()).asFloatBuffer();
  private final float[] style = new float[4],
      detail = new float[4],
      primary = new float[3],
      secondary = new float[3];
  private final int[] locations = new int[7];
  private final int widthLimit, fps;
  private long start, lastFrame;
  private int program, width, height;
  private boolean running;

  SignalRainSceneView(Context context) {
    super(context);
    SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
    Random random = new Random();
    SignalRainOptions options =
        SignalRainOptions.resolve(
            prefs.getString("density", "balanced"),
            prefs.getString("motion", "normal"),
            prefs.getString("palette", "green"),
            prefs.getString("brightness", "standard"),
            prefs.getString("glyphs", "fragments"),
            prefs.getBoolean("randomize_all", false),
            random);
    style[0] = options.speed;
    style[1] = options.count / 115f;
    style[2] = options.brightness;
    style[3] = options.glyphs == 0 ? 0 : options.glyphs == 2 ? 1 : 2;
    color(
        primary,
        options.palette == 1 ? 0xff30d8ff : options.palette == 2 ? 0xffffb850 : 0xff25ed77);
    for (int k = 0; k < 4; k++)
      detail[k] =
          RenderOptions.index(k, prefs.getString(RenderOptions.KEYS[k], RenderOptions.DEFAULTS[k]));
    widthLimit =
        new int[] {720, 960, 1440, 1920}
            [RenderOptions.index(4, prefs.getString("render_quality", "balanced"))];
    fps = new int[] {24, 30, 60}[RenderOptions.index(5, prefs.getString("frame_rate", "30"))];
    quad.put(new float[] {-1, -1, 1, -1, -1, 1, 1, 1}).position(0);
    setEGLContextClientVersion(2);
    setEGLConfigChooser(8, 8, 8, 0, 0, 0);
    setPreserveEGLContextOnPause(true);
    setRenderer(this);
    setRenderMode(RENDERMODE_CONTINUOUSLY);
  }

  void start() {
    if (running) return;
    running = true;
    onResume();
  }

  void stop() {
    if (!running) return;
    running = false;
    onPause();
  }

  @Override
  protected void onSizeChanged(int w, int h, int oldw, int oldh) {
    super.onSizeChanged(w, h, oldw, oldh);
    if (w > 0 && h > 0) {
      int target = Math.min(w, widthLimit);
      getHolder().setFixedSize(target, Math.max(1, Math.round(target * h / (float) w)));
    }
  }

  @Override
  public void onSurfaceCreated(GL10 unused, EGLConfig config) {
    int vertex =
        compile(
            GLES20.GL_VERTEX_SHADER,
            "attribute vec2 aPosition; void main(){gl_Position=vec4(aPosition,0.,1.);}");
    int fragment = compile(GLES20.GL_FRAGMENT_SHADER, readShader());
    program = GLES20.glCreateProgram();
    GLES20.glAttachShader(program, vertex);
    GLES20.glAttachShader(program, fragment);
    GLES20.glBindAttribLocation(program, 0, "aPosition");
    GLES20.glLinkProgram(program);
    int[] linked = new int[1];
    GLES20.glGetProgramiv(program, GLES20.GL_LINK_STATUS, linked, 0);
    if (linked[0] == 0) throw new IllegalStateException(GLES20.glGetProgramInfoLog(program));
    GLES20.glDeleteShader(vertex);
    GLES20.glDeleteShader(fragment);
    String[] names = {
      "uResolution", "uTime", "uStyle", "uDetail", "uPrimary", "uSecondary", "uGlyphs"
    };
    for (int k = 0; k < names.length; k++)
      locations[k] = GLES20.glGetUniformLocation(program, names[k]);
    GLES20.glUseProgram(program);
    int[] texture = new int[1];
    GLES20.glGenTextures(1, texture, 0);
    GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
    GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texture[0]);
    GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR);
    GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
    GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
    GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);
    android.graphics.Bitmap atlas =
        android.graphics.Bitmap.createBitmap(512, 768, android.graphics.Bitmap.Config.ARGB_8888);
    android.graphics.Canvas canvas = new android.graphics.Canvas(atlas);
    android.graphics.Paint paint =
        new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
    paint.setColor(android.graphics.Color.WHITE);
    paint.setTypeface(android.graphics.Typeface.MONOSPACE);
    paint.setTextSize(42);
    paint.setTextAlign(android.graphics.Paint.Align.CENTER);
    String[] alphabets = {
      "│┃╎╏┆┇┊┋╵╷╹╻┌┐└┘├┤┬┴┼╬╪╫╂╋╁╀╆╅╄╃",
      "0123456789ABCDEF⊕⊗⊙⊘⋈⋉⋊∑∏√∞∆∇◊⌘⌬",
      "⌁⌂⌃⌄⌅⌆⌇⌖⌗⌑⌓⌔⌕⌙⌜⌝⌞⌟⌬⌭⌮⌯⌰⌱⌲⌳⌴⌵⌶⌷⌸⌹"
    };
    for (int family = 0; family < 3; family++)
      for (int k = 0; k < 32; k++) {
        String symbol = String.valueOf(alphabets[family].charAt(k % alphabets[family].length()));
        canvas.drawText(symbol, (k % 8) * 64 + 32, (family * 4 + k / 8) * 64 + 47, paint);
      }
    android.opengl.GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, atlas, 0);
    atlas.recycle();
    GLES20.glUniform1i(locations[6], 0);
    if (start == 0) start = SystemClock.uptimeMillis();
  }

  @Override
  public void onSurfaceChanged(GL10 unused, int w, int h) {
    width = w;
    height = h;
    GLES20.glViewport(0, 0, w, h);
  }

  @Override
  public void onDrawFrame(GL10 unused) {
    long now = SystemClock.uptimeMillis();
    if (lastFrame != 0) {
      long wait = 1000 / fps - (now - lastFrame);
      if (wait > 0) SystemClock.sleep(wait);
    }
    lastFrame = SystemClock.uptimeMillis();
    GLES20.glUseProgram(program);
    GLES20.glUniform2f(locations[0], width, height);
    GLES20.glUniform1f(locations[1], (lastFrame - start) / 1000f);
    GLES20.glUniform4fv(locations[2], 1, style, 0);
    GLES20.glUniform4fv(locations[3], 1, detail, 0);
    GLES20.glUniform3fv(locations[4], 1, primary, 0);
    GLES20.glUniform3fv(locations[5], 1, secondary, 0);
    GLES20.glEnableVertexAttribArray(0);
    GLES20.glVertexAttribPointer(0, 2, GLES20.GL_FLOAT, false, 0, quad);
    GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);
  }

  private String readShader() {
    try (InputStream in = getContext().getAssets().open("scene.frag")) {
      ByteArrayOutputStream out = new ByteArrayOutputStream();
      byte[] data = new byte[4096];
      int size;
      while ((size = in.read(data)) != -1) out.write(data, 0, size);
      return out.toString("UTF-8");
    } catch (java.io.IOException error) {
      throw new IllegalStateException("The scene shader is missing", error);
    }
  }

  private static int compile(int type, String source) {
    int shader = GLES20.glCreateShader(type);
    GLES20.glShaderSource(shader, source);
    GLES20.glCompileShader(shader);
    int[] status = new int[1];
    GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, status, 0);
    if (status[0] == 0) throw new IllegalStateException(GLES20.glGetShaderInfoLog(shader));
    return shader;
  }

  private static void color(float[] out, int color) {
    out[0] = ((color >> 16) & 255) / 255f;
    out[1] = ((color >> 8) & 255) / 255f;
    out[2] = (color & 255) / 255f;
  }
}
