export function createHandwritingPad(canvasElement) {
  const canvas = document.createElement('canvas');
  const ctx = canvas.getContext('2d');
  
  // 设置canvas尺寸
  canvas.width = canvasElement.clientWidth;
  canvas.height = canvasElement.clientHeight;
  
  // 添加到容器
  canvasElement.innerHTML = '';
  canvasElement.appendChild(canvas);
  
  // 绘制四线三格
  drawGuidelines(ctx, canvas.width, canvas.height);
  
  let isDrawing = false;
  let lastX = 0;
  let lastY = 0;
  let path = [];
  
  const pad = {
    onPathUpdate: null,
    clear() {
      ctx.clearRect(0, 0, canvas.width, canvas.height);
      drawGuidelines(ctx, canvas.width, canvas.height);
      path = [];
      if (this.onPathUpdate) {
        this.onPathUpdate(path);
      }
    }
  };
  
  function drawGuidelines(ctx, width, height) {
    ctx.strokeStyle = '#ced4da';
    ctx.lineWidth = 1;
    ctx.setLineDash([5, 5]);
    
    // 绘制三行线
    const lineHeight = height / 4;
    for (let i = 1; i <= 3; i++) {
      ctx.beginPath();
      ctx.moveTo(0, i * lineHeight);
      ctx.lineTo(width, i * lineHeight);
      ctx.stroke();
    }
    
    ctx.setLineDash([]);
  }
  
  function startDrawing(e) {
    isDrawing = true;
    const rect = canvas.getBoundingClientRect();
    const x = (e.clientX || e.touches[0].clientX) - rect.left;
    const y = (e.clientY || e.touches[0].clientY) - rect.top;
    
    lastX = x;
    lastY = y;
    path.push({ x, y });
  }
  
  function draw(e) {
    if (!isDrawing) return;
    
    e.preventDefault();
    const rect = canvas.getBoundingClientRect();
    const x = (e.clientX || e.touches[0].clientX) - rect.left;
    const y = (e.clientY || e.touches[0].clientY) - rect.top;
    
    ctx.strokeStyle = '#333';
    ctx.lineWidth = 3;
    ctx.lineCap = 'round';
    ctx.lineJoin = 'round';
    
    ctx.beginPath();
    ctx.moveTo(lastX, lastY);
    ctx.lineTo(x, y);
    ctx.stroke();
    
    lastX = x;
    lastY = y;
    path.push({ x, y });
    
    if (pad.onPathUpdate) {
      pad.onPathUpdate(path);
    }
  }
  
  function stopDrawing() {
    isDrawing = false;
  }
  
  // 添加事件监听器
  canvas.addEventListener('mousedown', startDrawing);
  canvas.addEventListener('mousemove', draw);
  canvas.addEventListener('mouseup', stopDrawing);
  canvas.addEventListener('mouseout', stopDrawing);
  
  // 移动端支持
  canvas.addEventListener('touchstart', (e) => {
    startDrawing(e.touches[0]);
  });
  
  canvas.addEventListener('touchmove', (e) => {
    draw(e.touches[0]);
  });
  
  canvas.addEventListener('touchend', stopDrawing);
  
  return pad;
}