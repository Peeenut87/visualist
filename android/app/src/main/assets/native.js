/* Native-only bridge, loaded only by the bundled trusted app origin. */
(() => {
 if (location.origin !== 'https://appassets.androidplatform.net' || !window.VisuAListNative) return;
 try { Object.defineProperty(navigator,'clipboard',{configurable:true,value:{writeText:async text=>{VisuAListNative.copyText(String(text));}}}); } catch {}
 try { Object.defineProperty(navigator,'share',{configurable:true,value:async d=>{VisuAListNative.shareUrl(String(d.title||''),String(d.url||''));}}); } catch {}
})();
