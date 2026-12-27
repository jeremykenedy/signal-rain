precision highp float;
uniform vec2 uResolution;
uniform float uTime;
uniform vec4 uStyle;
uniform vec4 uDetail;
uniform vec3 uPrimary;
uniform sampler2D uGlyphs;
float hash(vec2 p){return fract(sin(dot(p,vec2(127.1,311.7)))*43758.5453);}
vec2 rotate(vec2 p,float a){return mat2(cos(a),-sin(a),sin(a),cos(a))*p;}
vec3 layer(vec2 p,float depth){
 float scale=mix(20.,40.,depth);p*=scale;
 vec2 id=floor(p);float seed=hash(vec2(id.x,depth*71.));
 float speedSeed=hash(vec2(id.x+19.71,depth*93.27+4.17));
 float phaseSeed=hash(vec2(id.x+73.19,depth*41.71+7.13));
 float speed=(.75+speedSeed*1.7)*uStyle.x;
 float head=mod(-uTime*speed*7.+phaseSeed*70.,70.);
 float gap=mod(head-id.y+70.,70.);
 float trail=6.+uDetail.w*8.+seed*10.;
 float fade=pow(max(0.,1.-gap/trail),1.7);
 float alive=step(seed,clamp(uStyle.y,.1,.95));
 float symbol=mod(floor(hash(vec2(id.x,id.y+floor(uTime*2.5)))*32.),32.);
 vec2 uv=fract(p);uv.y=1.-uv.y;
 vec2 atlas=(vec2(mod(symbol,8.),floor(symbol/8.)+uStyle.w*4.)+uv)/vec2(8.,12.);
 float glyph=texture2D(uGlyphs,atlas).a;
 vec2 texel=vec2(1./512.,1./768.);
 float bloom=texture2D(uGlyphs,atlas+vec2(texel.x*2.,0.)).a;
 bloom+=texture2D(uGlyphs,atlas-vec2(texel.x*2.,0.)).a;
 bloom+=texture2D(uGlyphs,atlas+vec2(0.,texel.y*2.)).a;
 bloom+=texture2D(uGlyphs,atlas-vec2(0.,texel.y*2.)).a;
 float focus=mix(.48,1.,depth);
 float headLight=exp(-gap*.8);
 vec3 color=mix(uPrimary,vec3(.83,1.,.94),headLight);
 vec2 local=fract(p)-.5;
 float halo=exp(-dot(local,local)*12.0)*uDetail.z*.055;
 float shaft=exp(-local.x*local.x*60.)*uDetail.z*.015;
 return color*(glyph*2.15+bloom*.18*uDetail.z+halo+shaft)*fade*alive*focus;
}
void main(){
 vec2 uv=(gl_FragCoord.xy-.5*uResolution)/uResolution.y;
 float t=uTime*.08;float camera=uDetail.y;
 vec2 offset=vec2(sin(t)*.055,cos(t*.7)*.025)*min(camera,1.);
 if(camera>1.5)offset+=vec2(t*.07,t*.025);
 vec3 color=vec3(.001,.003,.004);
 for(int i=0;i<4;i++){
  float depth=float(i)/3.;
  float active=step(float(i),1.+uDetail.x);
  vec2 p=rotate(uv,(sin(t*.3)*.015)*camera);
  p=p*(.7+depth*.9)+offset*(depth+.3)+vec2(float(i)*9.57,float(i)*3.17);
  color+=layer(p,depth)*active*.58;
 }
 float fog=exp(-abs(uv.x)*2.0)*.009;
 color+=uPrimary*fog;
 color*=uStyle.z;
 color*=max(.4,1.-dot(uv,uv)*.38);
 color=vec3(1.)-exp(-color*1.6);
 color=pow(max(color,vec3(0.)),vec3(.4545));
 gl_FragColor=vec4(color,1.);
}
