class Settings extends HTMLElement {
  constructor() {
    super();
    this.attachShadow({ mode: 'open' });
  }

  connectedCallback() {
    this.render();
  }

  render() {
    this.shadowRoot.innerHTML = `
      <style>
        :host {
          display: block;
          width: 90%;
          max-width: 500px;
          margin: 20px auto;
          padding: 30px;
          background: white;
          border-radius: var(--card-border-radius);
          box-shadow: var(--card-shadow);
          font-family: var(--chinese-font);
        }
        
        .header {
          text-align: center;
          margin-bottom: 30px;
        }
        
        .header h2 {
          color: var(--primary-color);
          margin-bottom: 10px;
        }
        
        .setting-item {
          display: flex;
          justify-content: space-between;
          align-items: center;
          padding: 15px 0;
          border-bottom: 1px solid #eee;
        }
        
        .setting-item:last-child {
          border-bottom: none;
        }
        
        .setting-label {
          font-size: 18px;
        }
        
        .toggle-switch {
          position: relative;
          display: inline-block;
          width: 60px;
          height: 34px;
        }
        
        .toggle-switch input {
          opacity: 0;
          width: 0;
          height: 0;
        }
        
        .slider {
          position: absolute;
          cursor: pointer;
          top: 0;
          left: 0;
          right: 0;
          bottom: 0;
          background-color: #ccc;
          transition: .4s;
          border-radius: 34px;
        }
        
        .slider:before {
          position: absolute;
          content: "";
          height: 26px;
          width: 26px;
          left: 4px;
          bottom: 4px;
          background-color: white;
          transition: .4s;
          border-radius: 50%;
        }
        
        input:checked + .slider {
          background-color: var(--primary-color);
        }
        
        input:checked + .slider:before {
          transform: translateX(26px);
        }
        
        .back-btn {
          background: var(--primary-color);
          color: white;
          border: none;
          padding: 12px 30px;
          font-size: 16px;
          border-radius: 30px;
          cursor: pointer;
          margin-top: 20px;
          display: block;
          margin-left: auto;
          margin-right: auto;
        }
      </style>
      
      <div class="header">
        <h2>设置</h2>
        <p>个性化你的学习体验</p>
      </div>
      
      <div class="setting-item">
        <div class="setting-label">暗黑模式</div>
        <label class="toggle-switch">
          <input type="checkbox" id="darkModeToggle">
          <span class="slider"></span>
        </label>
      </div>
      
      <div class="setting-item">
        <div class="setting-label">音效</div>
        <label class="toggle-switch">
          <input type="checkbox" id="soundToggle" checked>
          <span class="slider"></span>
        </label>
      </div>
      
      <div class="setting-item">
        <div class="setting-label">震动反馈</div>
        <label class="toggle-switch">
          <input type="checkbox" id="vibrateToggle" checked>
          <span class="slider"></span>
        </label>
      </div>
      
      <div class="setting-item">
        <div class="setting-label">离线缓存</div>
        <label class="toggle-switch">
          <input type="checkbox" id="offlineToggle" checked>
          <span class="slider"></span>
        </label>
      </div>
      
      <button class="back-btn" id="backBtn">保存并返回</button>
    `;

    // 添加事件监听器
    this.shadowRoot.getElementById('backBtn').addEventListener('click', () => {
      const settings = {
        darkMode: this.shadowRoot.getElementById('darkModeToggle').checked,
        sound: this.shadowRoot.getElementById('soundToggle').checked,
        vibrate: this.shadowRoot.getElementById('vibrateToggle').checked,
        offline: this.shadowRoot.getElementById('offlineToggle').checked
      };
      
      this.dispatchEvent(new CustomEvent('save-settings', {
        detail: settings
      }));
    });
  }
}

// 检查元素是否已定义，避免重复定义
if (!customElements.get('app-settings')) {
  customElements.define('app-settings', Settings);
}