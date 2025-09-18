// 通过JavaScript动态导入CSS，而不是在shadow DOM中使用@import
import '../styles/variables.css';

// 条件性导入组件以避免重复定义
if (!customElements.get('word-card')) {
  import('../components/WordCard.js');
}

if (!customElements.get('statistics-report')) {
  import('../components/StatisticsReport.js');
}

if (!customElements.get('favorites-list')) {
  import('../components/Favorites.js');
}

if (!customElements.get('app-settings')) {
  import('../components/Settings.js');
}

// 注册Service Worker以支持离线功能
if ('serviceWorker' in navigator) {
  window.addEventListener('load', () => {
    navigator.serviceWorker.register('/sw.js')
      .then(registration => {
        console.log('SW registered: ', registration);
      })
      .catch(registrationError => {
        console.log('SW registration failed: ', registrationError);
      });
  });
}

class WordCardApp extends HTMLElement {
  constructor() {
    super();
    this.attachShadow({ mode: 'open' });
    this.currentWordIndex = 0;
    this.wordList = [];
    this.favorites = [];
    this.settings = {
      darkMode: false,
      sound: true,
      vibrate: true,
      offline: true
    };
    this.view = 'learning'; // learning, statistics, favorites, settings
  }

  connectedCallback() {
    // 避免重复初始化
    if (this.initialized) return;
    this.initialized = true;
    
    this.loadWordData().then(() => {
      this.render();
      this.showCurrentView();
    });
  }

  async loadWordData() {
    try {
      // 检查是否在webpack开发服务器环境中
      let dataUrl;
      if (window.location.hostname === 'localhost' || window.location.hostname === '127.0.0.1') {
        // 开发环境使用相对路径
        dataUrl = '/data/wordData.json';
      } else {
        // 生产环境使用相对路径
        dataUrl = './data/wordData.json';
      }
      
      const response = await fetch(dataUrl);
      // 检查响应是否成功
      if (!response.ok) {
        throw new Error(`HTTP error! status: ${response.status}`);
      }
      this.wordList = await response.json();
    } catch (error) {
      console.error('Failed to load word data:', error);
      // 使用默认数据
      this.wordList = [
        {
          "id": "umbrella_1",
          "word": "umbrella",
          "phonetic": "/ʌmˈbrɛlə/",
          "chinese": "雨伞",
          "copy": "下雨啦！umbrella 撑起小伞，雨点噼啪全挡外！",
          "audio": "umbrella.mp3",
          "difficulty": 2,
          "tags": ["weather", "noun"]
        },
        {
          "id": "volcano_1",
          "word": "volcano",
          "phonetic": "/vɒlˈkeɪnəʊ/",
          "chinese": "火山",
          "copy": "轰隆隆！volcano 火山喷发，岩浆像橙汁咕嘟咕嘟！",
          "audio": "volcano.mp3",
          "difficulty": 3,
          "tags": ["nature", "noun"]
        },
        {
          "id": "whisper_1",
          "word": "whisper",
          "phonetic": "/ˈwɪspə/",
          "chinese": "悄悄话",
          "copy": "嘘——whisper 悄悄话，小风在耳边说秘密。",
          "audio": "whisper.mp3",
          "difficulty": 2,
          "tags": ["communication", "verb"]
        }
      ];
    }
  }

  render() {
    // 避免重复渲染
    if (this.rendered) return;
    this.rendered = true;
    
    this.shadowRoot.innerHTML = `
      <style>
        :host {
          display: block;
          min-height: 100vh;
          background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
          padding: 20px 0;
          font-family: var(--chinese-font);
        }
        
        :host(.dark-mode) {
          background: linear-gradient(135deg, #2c3e50 0%, #34495e 100%);
        }
        
        .app-container {
          max-width: 600px;
          margin: 0 auto;
          padding: 20px;
        }
        
        .header {
          text-align: center;
          color: white;
          margin-bottom: 30px;
          display: flex;
          justify-content: space-between;
          align-items: center;
        }
        
        .header h1 {
          font-size: 28px;
          margin-bottom: 10px;
          flex: 1;
          text-align: center;
        }
        
        .header-actions {
          display: flex;
          gap: 15px;
        }
        
        .header-btn {
          background: none;
          border: none;
          color: white;
          font-size: 24px;
          cursor: pointer;
          width: 40px;
          height: 40px;
          border-radius: 50%;
          display: flex;
          align-items: center;
          justify-content: center;
        }
        
        .header-btn:hover {
          background: rgba(255, 255, 255, 0.2);
        }
        
        .progress-bar {
          height: 8px;
          background: rgba(255, 255, 255, 0.3);
          border-radius: 4px;
          overflow: hidden;
          margin-bottom: 30px;
        }
        
        .progress-fill {
          height: 100%;
          background: white;
          width: 0%;
          transition: width 0.3s ease;
        }
        
        .view-container {
          min-height: 400px;
          position: relative;
        }
        
        .nav-tabs {
          display: flex;
          justify-content: center;
          gap: 10px;
          margin-bottom: 20px;
        }
        
        .nav-tab {
          background: rgba(255, 255, 255, 0.2);
          color: white;
          border: none;
          padding: 10px 20px;
          border-radius: 20px;
          cursor: pointer;
        }
        
        .nav-tab.active {
          background: white;
          color: var(--primary-color);
        }
      </style>
      
      <div class="app-container">
        <div class="header">
          <div class="header-actions">
            <button class="header-btn" id="favoritesBtn" title="收藏夹">❤️</button>
          </div>
          <h1>英语单词卡片</h1>
          <div class="header-actions">
            <button class="header-btn" id="settingsBtn" title="设置">⚙️</button>
          </div>
        </div>
        
        <div class="progress-bar" id="progressContainer">
          <div class="progress-fill" id="progressFill"></div>
        </div>
        
        <div class="nav-tabs">
          <button class="nav-tab active" data-view="learning">学习</button>
          <button class="nav-tab" data-view="statistics">统计</button>
        </div>
        
        <div class="view-container" id="viewContainer"></div>
      </div>
    `;
    
    this.setupEventListeners();
  }
  
  setupEventListeners() {
    // 头部按钮事件
    const favoritesBtn = this.shadowRoot.getElementById('favoritesBtn');
    if (favoritesBtn) {
      favoritesBtn.addEventListener('click', () => {
        this.view = 'favorites';
        this.showCurrentView();
      });
    }
    
    const settingsBtn = this.shadowRoot.getElementById('settingsBtn');
    if (settingsBtn) {
      settingsBtn.addEventListener('click', () => {
        this.view = 'settings';
        this.showCurrentView();
      });
    }
    
    // 导航标签事件
    const navTabs = this.shadowRoot.querySelectorAll('.nav-tab');
    navTabs.forEach(tab => {
      tab.addEventListener('click', () => {
        this.view = tab.dataset.view;
        this.showCurrentView();
        
        // 更新活动标签
        navTabs.forEach(t => t.classList.remove('active'));
        tab.classList.add('active');
      });
    });
  }

  showCurrentView() {
    const container = this.shadowRoot.getElementById('viewContainer');
    const progressContainer = this.shadowRoot.getElementById('progressContainer');
    
    if (!container || !progressContainer) return;
    
    // 更新活动标签
    const navTabs = this.shadowRoot.querySelectorAll('.nav-tab');
    navTabs.forEach(tab => {
      tab.classList.toggle('active', tab.dataset.view === this.view);
    });
    
    switch (this.view) {
      case 'learning':
        progressContainer.style.display = 'block';
        this.showCurrentWord();
        break;
        
      case 'statistics':
        progressContainer.style.display = 'none';
        this.showStatistics();
        break;
        
      case 'favorites':
        progressContainer.style.display = 'none';
        this.showFavorites();
        break;
        
      case 'settings':
        progressContainer.style.display = 'none';
        this.showSettings();
        break;
    }
  }

  showCurrentWord() {
    if (this.currentWordIndex >= this.wordList.length) {
      this.showCompletion();
      return;
    }

    const container = this.shadowRoot.getElementById('viewContainer');
    const progressFill = this.shadowRoot.getElementById('progressFill');
    
    if (!container || !progressFill) return;
    
    // 更新进度条
    const progress = ((this.currentWordIndex) / this.wordList.length) * 100;
    progressFill.style.width = `${progress}%`;
    
    // 创建单词卡片
    const wordCard = document.createElement('word-card');
    wordCard.setAttribute('word-data', JSON.stringify(this.wordList[this.currentWordIndex]));
    
    // 监听下一单词事件
    wordCard.addEventListener('next-word', () => {
      this.currentWordIndex++;
      this.showCurrentWord();
    });
    
    container.innerHTML = '';
    container.appendChild(wordCard);
  }

  showStatistics() {
    const container = this.shadowRoot.getElementById('viewContainer');
    if (!container) return;
    
    // 模拟统计数据
    const stats = {
      accuracy: 85,
      speed: 4,
      mastery: 78,
      favorites: this.favorites.length
    };
    
    const report = document.createElement('statistics-report');
    report.setAttribute('statistics', JSON.stringify(stats));
    
    report.addEventListener('restart', () => {
      this.currentWordIndex = 0;
      this.view = 'learning';
      this.showCurrentView();
    });
    
    report.addEventListener('review', () => {
      // 这里应该加载错误单词列表
      alert('复习模式功能将在后续版本中实现');
    });
    
    container.innerHTML = '';
    container.appendChild(report);
  }

  showFavorites() {
    const container = this.shadowRoot.getElementById('viewContainer');
    if (!container) return;
    
    const favoritesList = document.createElement('favorites-list');
    favoritesList.setAttribute('favorites', JSON.stringify(this.favorites));
    
    favoritesList.addEventListener('remove-favorite', (e) => {
      this.favorites.splice(e.detail.index, 1);
      this.showFavorites();
    });
    
    favoritesList.addEventListener('play-audio', (e) => {
      console.log('播放发音:', e.detail.word);
      // 这里应该播放单词发音
    });
    
    favoritesList.addEventListener('back', () => {
      this.view = 'learning';
      this.showCurrentView();
    });
    
    container.innerHTML = '';
    container.appendChild(favoritesList);
  }

  showSettings() {
    const container = this.shadowRoot.getElementById('viewContainer');
    if (!container) return;
    
    const settings = document.createElement('app-settings');
    
    settings.addEventListener('save-settings', (e) => {
      this.settings = e.detail;
      
      // 应用暗黑模式
      if (this.settings.darkMode) {
        this.shadowRoot.host.classList.add('dark-mode');
      } else {
        this.shadowRoot.host.classList.remove('dark-mode');
      }
      
      this.view = 'learning';
      this.showCurrentView();
    });
    
    container.innerHTML = '';
    container.appendChild(settings);
  }

  showCompletion() {
    const container = this.shadowRoot.getElementById('viewContainer');
    const progressFill = this.shadowRoot.getElementById('progressFill');
    const progressContainer = this.shadowRoot.getElementById('progressContainer');
    
    if (!container || !progressFill || !progressContainer) return;
    
    progressContainer.style.display = 'block';
    progressFill.style.width = '100%';
    
    container.innerHTML = `
      <div style="
        text-align: center;
        background: white;
        padding: 40px 20px;
        border-radius: var(--card-border-radius);
        box-shadow: var(--card-shadow);
      ">
        <h2 style="color: var(--success-color); margin-bottom: 20px;">🎉 完成练习！</h2>
        <p style="font-size: 18px; margin-bottom: 30px;">你已经完成了所有单词的学习</p>
        <button style="
          background: var(--primary-color);
          color: white;
          border: none;
          padding: 12px 30px;
          font-size: 18px;
          border-radius: 30px;
          cursor: pointer;
          margin: 0 10px;
        " id="reviewCompletedBtn">复习错词</button>
        <button style="
          background: var(--success-color);
          color: white;
          border: none;
          padding: 12px 30px;
          font-size: 18px;
          border-radius: 30px;
          cursor: pointer;
          margin: 0 10px;
        " id="restartCompletedBtn">重新开始</button>
      </div>
    `;
    
    const restartBtn = container.querySelector('#restartCompletedBtn');
    if (restartBtn) {
      restartBtn.addEventListener('click', () => {
        this.currentWordIndex = 0;
        this.view = 'learning';
        this.showCurrentView();
      });
    }
    
    const reviewBtn = container.querySelector('#reviewCompletedBtn');
    if (reviewBtn) {
      reviewBtn.addEventListener('click', () => {
        alert('复习模式功能将在后续版本中实现');
      });
    }
  }
}

// 检查元素是否已定义，避免重复定义
if (!customElements.get('word-card-app')) {
  customElements.define('word-card-app', WordCardApp);
}