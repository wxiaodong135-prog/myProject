class StatisticsReport extends HTMLElement {
  constructor() {
    super();
    this.attachShadow({ mode: 'open' });
  }

  static get observedAttributes() {
    return ['statistics'];
  }

  attributeChangedCallback(name, oldValue, newValue) {
    if (name === 'statistics' && newValue) {
      this.statistics = JSON.parse(newValue);
      this.render();
    }
  }

  connectedCallback() {
    this.render();
  }

  render() {
    const stats = this.statistics || {
      accuracy: 0,
      speed: 0,
      mastery: 0,
      favorites: 0
    };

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
        
        .radar-chart {
          width: 200px;
          height: 200px;
          margin: 0 auto 30px;
          position: relative;
        }
        
        .radar-bg {
          width: 100%;
          height: 100%;
          border-radius: 50%;
          background: conic-gradient(
            #6366F1 0% ${stats.mastery}%,
            #22C55E 0% ${stats.mastery + stats.accuracy}%,
            #EF4444 0% ${stats.mastery + stats.accuracy + stats.speed}%,
            #FBBF24 0% 100%
          );
        }
        
        .stats-grid {
          display: grid;
          grid-template-columns: repeat(2, 1fr);
          gap: 20px;
        }
        
        .stat-item {
          text-align: center;
          padding: 15px;
          border-radius: 8px;
          background: #f8f9fa;
        }
        
        .stat-value {
          font-size: 24px;
          font-weight: bold;
          margin-bottom: 5px;
        }
        
        .stat-label {
          font-size: 14px;
          color: #666;
        }
        
        .actions {
          text-align: center;
          margin-top: 30px;
        }
        
        .btn {
          background: var(--primary-color);
          color: white;
          border: none;
          padding: 12px 30px;
          font-size: 16px;
          border-radius: 30px;
          cursor: pointer;
          margin: 0 10px;
        }
        
        .btn.secondary {
          background: #6c757d;
        }
      </style>
      
      <div class="header">
        <h2>学习报告</h2>
        <p>本次学习成果展示</p>
      </div>
      
      <div class="radar-chart">
        <div class="radar-bg"></div>
      </div>
      
      <div class="stats-grid">
        <div class="stat-item">
          <div class="stat-value" style="color: var(--primary-color);">${stats.mastery}%</div>
          <div class="stat-label">熟练度</div>
        </div>
        <div class="stat-item">
          <div class="stat-value" style="color: var(--success-color);">${stats.accuracy}%</div>
          <div class="stat-label">准确率</div>
        </div>
        <div class="stat-item">
          <div class="stat-value" style="color: var(--error-color);">${stats.speed}词/分</div>
          <div class="stat-label">速度</div>
        </div>
        <div class="stat-item">
          <div class="stat-value" style="color: var(--warning-color);">${stats.favorites}</div>
          <div class="stat-label">收藏数</div>
        </div>
      </div>
      
      <div class="actions">
        <button class="btn secondary" id="reviewBtn">复习错词</button>
        <button class="btn" id="restartBtn">重新开始</button>
      </div>
    `;

    this.shadowRoot.getElementById('restartBtn').addEventListener('click', () => {
      this.dispatchEvent(new CustomEvent('restart'));
    });

    this.shadowRoot.getElementById('reviewBtn').addEventListener('click', () => {
      this.dispatchEvent(new CustomEvent('review'));
    });
  }
}

// 检查元素是否已定义，避免重复定义
if (!customElements.get('statistics-report')) {
  customElements.define('statistics-report', StatisticsReport);
}