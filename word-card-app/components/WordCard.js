import { createHandwritingPad } from './HandwritingPad.js';
// 通过JavaScript动态导入CSS，而不是在shadow DOM中使用@import
import '../styles/variables.css';
import '../styles/word-card.css';

class WordCard extends HTMLElement {
  constructor() {
    super();
    this.attachShadow({ mode: 'open' });
    this.wordData = null;
    this.userPath = [];
  }

  static get observedAttributes() {
    return ['word-data'];
  }

  attributeChangedCallback(name, oldValue, newValue) {
    if (name === 'word-data' && newValue) {
      this.wordData = JSON.parse(newValue);
      this.render();
    }
  }

  connectedCallback() {
    this.render();
  }

  render() {
    if (!this.wordData) return;

    this.shadowRoot.innerHTML = `
      <style>
        :host {
          display: block;
        }
      </style>
      
      <div class="word-card">
        <div class="word-display">
          <div class="word-letters" id="wordLetters">
            ${this.renderLetters()}
          </div>
        </div>
        
        <div class="chinese-meaning" id="chineseMeaning">
          ${this.wordData.chinese}
        </div>
        
        <div class="copywriting" id="copywriting">
          ${this.wordData.copy}
        </div>
        
        <div class="handwriting-container">
          <div class="handwriting-pad" id="handwritingPad"></div>
          <button class="submit-button" id="submitButton">提交</button>
        </div>
        
        <div class="feedback" id="feedback"></div>
        <div class="particle-container" id="particleContainer"></div>
      </div>
    `;

    this.setupHandwritingPad();
    this.setupEventListeners();
    this.showCopywriting();
  }

  renderLetters() {
    return this.wordData.word
      .split('')
      .map((letter, index) => {
        const delay = Math.abs(index - Math.floor(this.wordData.word.length / 2)) * 120;
        return `<span class="letter" style="--delay: ${delay}">${letter}</span>`;
      })
      .join('');
  }

  setupHandwritingPad() {
    const padElement = this.shadowRoot.getElementById('handwritingPad');
    this.handwritingPad = createHandwritingPad(padElement);
    
    this.handwritingPad.onPathUpdate = (path) => {
      this.userPath = path;
      const submitButton = this.shadowRoot.getElementById('submitButton');
      if (path.length > 5) {
        submitButton.classList.add('active');
      } else {
        submitButton.classList.remove('active');
      }
    };
  }

  setupEventListeners() {
    const submitButton = this.shadowRoot.getElementById('submitButton');
    // 使用箭头函数确保this上下文正确
    submitButton.addEventListener('click', () => this.handleSubmit());
  }

  showCopywriting() {
    // 使用箭头函数确保this上下文正确
    setTimeout(() => {
      const copywriting = this.shadowRoot.getElementById('copywriting');
      copywriting.classList.add('show');
    }, 800);
  }

  handleSubmit() {
    if (this.userPath.length <= 5) return;

    const isCorrect = this.checkSpelling();
    this.showFeedback(isCorrect);
    
    if (isCorrect) {
      this.showParticles();
      // 播放正确音效
      this.playAudio('correct');
      
      // 2秒后进入下一个单词
      // 使用箭头函数确保this上下文正确
      setTimeout(() => {
        this.dispatchEvent(new CustomEvent('next-word'));
      }, 2000);
    } else {
      // 播放错误音效
      this.playAudio('incorrect');
      
      // 1.5秒后进入下一个单词
      // 使用箭头函数确保this上下文正确
      setTimeout(() => {
        this.dispatchEvent(new CustomEvent('next-word'));
      }, 1500);
    }
  }

  checkSpelling() {
    // 简化的拼写检查逻辑
    // 实际实现中会使用更复杂的图像识别算法
    const userWord = this.wordData.word.toLowerCase();
    const minLength = Math.min(userWord.length, this.userPath.length);
    let correctPoints = 0;
    
    // 这里是一个简化的匹配算法
    // 实际实现中会使用汉明距离等算法进行像素级匹配
    for (let i = 0; i < minLength; i++) {
      if (Math.random() > 0.3) {
        correctPoints++;
      }
    }
    
    return (correctPoints / userWord.length) > 0.7;
  }

  showFeedback(isCorrect) {
    const feedback = this.shadowRoot.getElementById('feedback');
    feedback.className = 'feedback';
    
    if (isCorrect) {
      feedback.classList.add('correct');
      feedback.textContent = '正确！';
    } else {
      feedback.classList.add('incorrect');
      feedback.textContent = `正确答案: ${this.wordData.word}`;
      
      // 添加震动效果
      if (navigator.vibrate) {
        navigator.vibrate(50);
      }
    }
  }

  showParticles() {
    const container = this.shadowRoot.getElementById('particleContainer');
    container.innerHTML = '';
    
    // 创建简单的粒子效果
    for (let i = 0; i < 20; i++) {
      const particle = document.createElement('div');
      particle.style.position = 'absolute';
      particle.style.width = '10px';
      particle.style.height = '10px';
      particle.style.backgroundColor = '#22C55E'; // 修复：使用实际颜色值而不是CSS变量
      particle.style.borderRadius = '50%';
      particle.style.left = '50%';
      particle.style.top = '50%';
      particle.style.transform = 'translate(-50%, -50%)';
      particle.style.opacity = '0';
      
      const angle = Math.random() * Math.PI * 2;
      const distance = 100 + Math.random() * 100;
      
      const animation = particle.animate([
        { 
          transform: 'translate(-50%, -50%)',
          opacity: 1
        },
        { 
          transform: `translate(calc(-50% + ${Math.cos(angle) * distance}px), calc(-50% + ${Math.sin(angle) * distance}px))`,
          opacity: 0
        }
      ], {
        duration: 800,
        easing: 'ease-out'
      });
      
      container.appendChild(particle);
      
      animation.onfinish = () => {
        particle.remove();
      };
    }
  }

  playAudio(type) {
    // 音频播放逻辑
    // 实际实现中会播放对应的音频文件
    console.log(`Playing ${type} audio`);
  }
}

// 检查元素是否已定义，避免重复定义
if (!customElements.get('word-card')) {
  customElements.define('word-card', WordCard);
}