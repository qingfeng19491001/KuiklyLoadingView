import { KRAny } from '@kuikly-open/render';
import { KuiklyRenderBaseModule } from '@kuikly-open/render';
import { KuiklyRenderCallback } from '@kuikly-open/render';
import { promptAction } from '@kit.ArkUI';

/**
 * Demo host bridge — only toast used by Loading demos.
 */
export class KRBridgeModule extends KuiklyRenderBaseModule {
  static readonly MODULE_NAME = "HRBridgeModule";
  static readonly TOAST = "toast";

  syncMode(): boolean {
    return false;
  }

  call(method: string, params: KRAny, callback: KuiklyRenderCallback): KRAny {
    switch (method) {
      case KRBridgeModule.TOAST: {
        this.toast(params);
        break;
      }
      default:
        break;
    }
    return null;
  }

  private toast(params: KRAny) {
    if (params == null) {
      return;
    }
    try {
      const records = (typeof params === 'string'
        ? JSON.parse(params as string)
        : params) as Record<string, string>;
      const content = records['content'] ?? '';
      promptAction.showToast({ message: content, duration: 2000 });
    } catch (e) {
      console.log(`KuiklyRender toast failed: ${JSON.stringify(params)}`);
    }
  }
}
