// 用户调用 Print(dom, options)
//     ↓
// 1. 合并默认配置与用户配置
//     ↓
// 2. 解析 dom → 获取真实 DOM 元素
//     ↓
// 3. 如果配置了 setDomHeightArr → 设置元素高度
//     ↓
// 4. 调用 init()
//     ↓
// 5. getStyle() → 收集页面所有样式 + 自定义样式
//     ↓
// 6. getHtml() → 获取 DOM 内容，同时同步表单状态、canvas 转图片
//     ↓
// 7. writeIframe(content) → 创建隐藏 iframe，写入内容
//     ↓
// 8. iframe onload → 执行 printBeforeFn → toPrint() 执行打印
//     ↓
// 9. 打印完成 → 移除 iframe → 执行 printDoneCallBack

// ==================== 接口定义 ====================
// 定义Print函数返回的接口类型，包含四个方法
interface PrintFunction {
  extendOptions: Function; // 扩展配置选项的方法
  getStyle: Function; // 获取页面样式的方法
  setDomHeight: Function; // 设置DOM元素高度的方法
  toPrint: Function; // 执行打印的方法
}

// ==================== 构造函数定义 ====================
// 定义Print构造函数，接受dom参数（选择器或DOM元素）和可选的options配置对象
const Print = function (dom, options?: object): PrintFunction {
  // 如果options未传入或为假值，初始化为空对象
  options = options || {};

  // 检查this是否是Print的实例，如果不是则通过new调用（支持无new调用）
  // @ts-expect-error 忽略TypeScript类型检查错误
  if (!(this instanceof Print)) return new Print(dom, options);

  // @ts-expect-error
  // 初始化默认配置对象
  this.conf = {
    styleStr: "", // 额外自定义样式字符串
    // Elements that need to dynamically get and set the height
    setDomHeightArr: [], // 需要动态设置高度的DOM元素选择器数组
    // Callback before printing
    printBeforeFn: null, // 打印前的回调函数
    // Callback after printing
    printDoneCallBack: null // 打印完成后的回调函数
  };

  // @ts-expect-error
  // 遍历默认配置的所有键
  for (const key in this.conf) {
    // 如果键存在且options中也有该属性（自有属性）
    if (key && options.hasOwnProperty(key)) {
      // @ts-expect-error
      // 用options中的值覆盖默认配置
      this.conf[key] = options[key];
    }
  }

  // 判断dom参数的类型
  if (typeof dom === "string") {
    // @ts-expect-error
    // 如果是字符串，当作CSS选择器使用，获取对应的DOM元素
    this.dom = document.querySelector(dom);
  } else {
    // @ts-expect-error
    // 如果不是字符串，判断是否为DOM元素，是则直接使用，否则取$el（兼容Vue组件）
    this.dom = this.isDOM(dom) ? dom : dom.$el;
  }

  // @ts-expect-error
  // 如果配置了需要设置高度的元素数组且不为空
  if (this.conf.setDomHeightArr && this.conf.setDomHeightArr.length) {
    // @ts-expect-error
    // 调用setDomHeight方法设置这些元素的高度
    this.setDomHeight(this.conf.setDomHeightArr);
  }

  // @ts-expect-error
  // 调用init方法初始化打印流程
  this.init();
};

// ==================== 原型方法定义 ====================
Print.prototype = {
  /**
   * init - 初始化打印方法
   */
  init: function (): void {
    // 获取样式内容（原页面样式 + 自定义样式）和DOM内容并拼接
    const content = this.getStyle() + this.getHtml();
    // 将拼接后的内容写入iframe
    this.writeIframe(content);
  },

  /**
   * Configuration property extension - 扩展配置属性
   * @param {Object} obj - 目标对象
   * @param {Object} obj2 - 源对象
   */
  extendOptions: function <T>(obj, obj2: T): T {
    // 遍历源对象的所有属性
    for (const k in obj2) {
      // 将源对象的属性复制到目标对象
      obj[k] = obj2[k];
    }
    // 返回扩展后的目标对象
    return obj;
  },

  /**
   * Copy all styles of the original page - 复制原页面的所有样式
   */
  getStyle: function (): string {
    let str = ""; // 初始化样式字符串
    // 获取页面中所有的style标签和link标签（外部样式表）
    const styles: NodeListOf<Element> = document.querySelectorAll("style,link");
    // 遍历所有样式元素
    for (let i = 0; i < styles.length; i++) {
      // 将每个样式元素的outerHTML拼接到字符串中
      str += styles[i].outerHTML;
    }
    // 添加隐藏.no-print元素的样式，并追加用户自定义样式
    str += `<style>.no-print{display:none;}${this.conf.styleStr}</style>`;
    // 返回完整的样式字符串
    return str;
  },

  // form assignment - 表单赋值处理
  getHtml: function (): Element {
    // 获取页面中所有的input、select、textarea、canvas元素
    const inputs = document.querySelectorAll("input");
    const selects = document.querySelectorAll("select");
    const textareas = document.querySelectorAll("textarea");
    const canvass = document.querySelectorAll("canvas");

    // 处理所有input元素，将动态状态固化为HTML属性
    for (let k = 0; k < inputs.length; k++) {
      // 如果是复选框或单选框
      if (inputs[k].type == "checkbox" || inputs[k].type == "radio") {
        // 如果被选中，设置checked属性
        if (inputs[k].checked == true) {
          inputs[k].setAttribute("checked", "checked");
        } else {
          // 否则移除checked属性
          inputs[k].removeAttribute("checked");
        }
      } else if (inputs[k].type == "text") {
        // 如果是文本输入框，将value值设置为value属性
        inputs[k].setAttribute("value", inputs[k].value);
      } else {
        // 其他类型的input，同样将value值设置为value属性
        inputs[k].setAttribute("value", inputs[k].value);
      }
    }

    // 处理所有textarea元素
    for (let k2 = 0; k2 < textareas.length; k2++) {
      if (textareas[k2].type == "textarea") {
        // 将value值赋给innerHTML，保留文本内容
        textareas[k2].innerHTML = textareas[k2].value;
      }
    }

    // 处理所有select下拉选择框
    for (let k3 = 0; k3 < selects.length; k3++) {
      if (selects[k3].type == "select-one") {
        // 获取select的所有子元素（option）
        const child = selects[k3].children;
        // 遍历所有子元素
        for (const i in child) {
          // 如果是OPTION标签
          if (child[i].tagName == "OPTION") {
            // 如果该选项被选中，设置selected属性
            if ((child[i] as any).selected == true) {
              child[i].setAttribute("selected", "selected");
            } else {
              // 否则移除selected属性
              child[i].removeAttribute("selected");
            }
          }
        }
      }
    }

    // 处理所有canvas画布元素
    for (let k4 = 0; k4 < canvass.length; k4++) {
      // 将canvas转换为PNG图片的dataURL
      const imageURL = canvass[k4].toDataURL("image/png");
      // 创建一个img元素
      const img = document.createElement("img");
      // 设置图片的src为canvas转换的图片数据
      img.src = imageURL;
      // 设置图片样式，最大宽度100%
      img.setAttribute("style", "max-width: 100%;");
      // 添加标记类，用于后续清理
      img.className = "isNeedRemove";
      // 将img插入到canvas的下一个兄弟元素之前（即canvas之后）
      canvass[k4].parentNode.insertBefore(img, canvass[k4].nextElementSibling);
    }

    // 返回要打印的DOM元素的outerHTML
    return this.dom.outerHTML;
  },

  /**
   * create iframe - 创建iframe
   */
  writeIframe: function (content) {
    let w: Document | Window; // 声明iframe的window对象
    let doc: Document; // 声明iframe的document对象
    // 创建一个iframe元素
    const iframe: HTMLIFrameElement = document.createElement("iframe");
    // 将iframe添加到body中，并获取添加后的iframe元素
    const f: HTMLIFrameElement = document.body.appendChild(iframe);
    // 设置iframe的id
    iframe.id = "myIframe";
    // 设置iframe样式：绝对定位，宽高为0，移到屏幕外（隐藏）
    iframe.setAttribute(
      "style",
      "position:fixed;top:-9999px;left:-9999px;width:100vw;height:100vh;border:none;opacity:0;pointer-events:none;"
    );

    // 获取iframe的contentWindow或contentDocument
    // eslint-disable-next-line prefer-const
    w = f.contentWindow || f.contentDocument;

    // 获取iframe的document对象
    // eslint-disable-next-line prefer-const
    doc = f.contentDocument || f.contentWindow.document;
    // 打开文档流
    doc.open();
    // 写入内容（样式+HTML）
    doc.write(content);
    // 关闭文档流
    doc.close();

    // 获取所有标记为需要移除的元素（canvas转换的img）
    const removes = document.querySelectorAll(".isNeedRemove");
    // 遍历并移除这些元素
    for (let k = 0; k < removes.length; k++) {
      removes[k].parentNode.removeChild(removes[k]);
    }

    // 保存this引用，供内部函数使用
    // eslint-disable-next-line @typescript-eslint/no-this-alias
    const _this = this;
    let isPrintDone = false; // 防止重复触发
    // iframe加载完成后的回调
    iframe.onload = function (): void {
      // 如果存在打印前回调函数，则执行
      if (_this.conf.printBeforeFn) {
        // 传入包含doc的对象，方便外部操作iframe内容
        _this.conf.printBeforeFn({ doc });
      }

      // ========== 监听系统打印完成 ==========
      const handleAfterPrint = function () {
        if (isPrintDone) return;
        isPrintDone = true;

        // console.log("系统打印已完成或取消");
        // 执行打印完成回调
        if (_this.conf.printDoneCallBack) {
          _this.conf.printDoneCallBack();
        }
        // 移除事件监听
        try {
          if (w.removeEventListener) {
            w.removeEventListener("afterprint", handleAfterPrint);
          }
        } catch (e) {
          // 忽略清理错误
          console.log("移除监听发生错误:" + e);
        }

        // message("laile", { type: "warning" });
        // 延迟移除 iframe，确保打印完成
        setTimeout(function () {
          if (iframe && iframe.parentNode) {
            document.body.removeChild(iframe);
          }
          // // 执行打印完成回调
          // if (_this.conf.printDoneCallBack) {
          //   _this.conf.printDoneCallBack();
          // }
        }, 200);
      };
      // 添加 afterprint 监听
      if (w.addEventListener) {
        w.addEventListener("afterprint", handleAfterPrint);
      }
      // 执行打印
      _this.toPrint(w);
      // 延迟100ms后执行清理
      // setTimeout(function () {
      //   // 从body中移除iframe
      //   document.body.removeChild(iframe);
      //   // 如果存在打印完成回调函数，则执行
      //   if (_this.conf.printDoneCallBack) {
      //     _this.conf.printDoneCallBack();
      //   }
      // }, 100);
    };
  },

  /**
   * Print - 执行打印
   */
  toPrint: function (frameWindow): void {
    try {
      // 延迟10ms后执行，确保内容已渲染
      setTimeout(function () {
        // 让iframe窗口获得焦点
        frameWindow.focus();
        try {
          // 尝试使用execCommand方式打印（兼容旧浏览器）
          if (!frameWindow.document.execCommand("print", false, null)) {
            // 如果execCommand返回false，使用标准print方法
            frameWindow.print();
          }
        } catch {
          // 如果出现异常，使用标准print方法
          frameWindow.print();
        }
        // 打印后关闭窗口（某些浏览器中关闭打印窗口）
        frameWindow.close();
      }, 10);
    } catch (err) {
      // 捕获并打印错误
      console.error(err);
    }
  },

  // 判断一个对象是否为DOM元素
  isDOM:
    typeof HTMLElement === "object"
      ? // 标准浏览器：使用instanceof判断
        function (obj) {
          return obj instanceof HTMLElement;
        }
      : // 旧浏览器：通过nodeType和nodeName判断
        function (obj) {
          return (
            obj &&
            typeof obj === "object" &&
            obj.nodeType === 1 &&
            typeof obj.nodeName === "string"
          );
        },

  /**
   * Set the height of the specified dom element by getting the existing height of the dom element and setting
   * 通过获取DOM元素的现有高度来设置其高度
   * @param {Array} arr - CSS选择器数组
   */
  setDomHeight(arr) {
    // 如果数组存在且不为空
    if (arr && arr.length) {
      // 遍历每个选择器
      arr.forEach(name => {
        // 查找所有匹配该选择器的元素
        const domArr = document.querySelectorAll(name);
        // 遍历每个匹配的元素
        domArr.forEach(dom => {
          // 获取元素的offsetHeight（实际渲染高度），设置为行内样式
          dom.style.height = dom.offsetHeight + "px";
        });
      });
    }
  }
};

// ==================== 导出模块 ====================
// 导出Print作为默认导出
export default Print;
