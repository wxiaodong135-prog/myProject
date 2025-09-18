class Favorites extends HTMLElement {
  constructor() {
    super();
    this.attachShadow({ mode: 'open' });
    this.favorites = [];
  }

  static get observedAttributes() {
    return ['favorites'];
  }

  attributeChangedCallback(name, oldValue, newValue) {
    if (name === 'favorites' && newValue) {
      this.favorites = JSON.parse(newValue);
      this.render();
    }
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
          color: var(--warning-color);
          margin-bottom: 10px;
        }
        
        .favorites-list {
          max-height: 400px;
          overflow-y: auto;
        }
        
        .favorite-item {
          display: flex;
          justify-content: space-between;
          align-items: center;
          padding: 15px;
          border-bottom: 1px solid #eee;
        }
        
        .favorite-item:last-child {
          border-bottom: none;
        }
        
        .word-info {
          flex: 1;
        }
        
        .word-info .word {
          font-family: var(--english-font);
          font-size: 24px;
          font-weight: bold;
          margin-bottom: 5px;
        }
        
        .word-info .chinese {
          font-size: 18px;
          color: #666;
        }
        
        .actions {
          display: flex;
          gap: 10px;
        }
        
        .btn {
          background: none;
          border: none;
          cursor: pointer;
          font-size: 18px;
          width: 36px;
          height: 36px;
          border-radius: 50%;
          display: flex;
          align-items: center;
          justify-content: center;
        }
        
        .btn.play {
          color: var(--primary-color);
        }
        
        .btn.remove {
          color: var(--error-color);
        }
        
        .btn:hover {
          background: #f0f0f0;
        }
        
        .empty-state {
          text-align: center;
          padding: 40px 20px;
          color: #999;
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
        <h2>我的收藏</h2>
        <p>已收藏的单词</p>
      </div>
      
      <div class="favorites-list">
        ${this.favorites.length > 0 
          ? this.favorites.map(item => `
              <div class="favorite-item">
                <div class="word-info">
                  <div class="word">${item.word}</div>
                  <div class="chinese">${item.chinese}</div>
                </div>
                <div class="actions">
                  <button class="btn play" title="播放发音">🔊</button>
                  <button class="btn remove" title="取消收藏">❤️</button>
                </div>
              </div>
            `).join('')
          : `
              <div class="empty-state">
                <p>暂无收藏单词</p>
                <p>在学习过程中点击 ❤ 收藏喜欢的单词</p>
              </div>
            `
        }
      </div>
      
      <button class="back-btn" id="backBtn">返回学习</button>
    `;

    // 添加事件监听器
    const removeButtons = this.shadowRoot.querySelectorAll('.btn.remove');
    removeButtons.forEach((btn, index) => {
      btn.addEventListener('click', () => {
        this.dispatchEvent(new CustomEvent('remove-favorite', {
          detail: { index }
        }));
      });
    });

    const playButtons = this.shadowRoot.querySelectorAll('.btn.play');
    playButtons.forEach((btn, index) => {
      btn.addEventListener('click', () => {
        this.dispatchEvent(new CustomEvent('play-audio', {
          detail: { word: this.favorites[index].word }
        }));
      });
    });

    this.shadowRoot.getElementById('backBtn').addEventListener('click', () => {
      this.dispatchEvent(new CustomEvent('back'));
    });
  }
}

// 检查元素是否已定义，避免重复定义
if (!customElements.get('favorites-list')) {
  customElements.define('favorites-list', Favorites);
}