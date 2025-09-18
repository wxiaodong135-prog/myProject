// 导入导出功能

// 批量导入任务功能
function importTasks() {
    const fileInput = document.getElementById('import-file');
    const files = fileInput.files;
    
    if (!files || files.length === 0) {
        showAlert('请选择至少一个TXT文件');
        return;
    }
    
    // 验证所有文件都是TXT格式
    for (let i = 0; i < files.length; i++) {
        if (!files[i].name.endsWith('.txt')) {
            showAlert(`请选择TXT格式的文件，"${files[i].name}" 不是TXT文件`);
            return;
        }
    }
    
    // 逐个处理文件
    let processedFiles = 0;
    let totalImportedCount = 0;
    
    for (let i = 0; i < files.length; i++) {
        const file = files[i];
        const reader = new FileReader();
        
        reader.onload = function(e) {
            try {
                const content = e.target.result;
                // 从文件名中提取日期
                const fileName = file.name;
                const dateMatch = fileName.match(/^(\d{4}-\d{2}-\d{2})/);
                let fileDate = '';
                if (dateMatch) {
                    fileDate = dateMatch[1];
                }
                
                const importedCount = parseTasksFromFile(content, fileDate);
                totalImportedCount += importedCount;
                processedFiles++;
                
                // 当所有文件都处理完毕时，更新界面并显示结果
                if (processedFiles === files.length) {
                    if (typeof renderTasks === 'function') {
                        // 应用筛选条件以更新任务列表
                        applyFilters();
                    }
                    if (typeof updateStats === 'function') {
                        updateStats();
                    }
                    if (typeof saveTasksToStorage === 'function') {
                        saveTasksToStorage(); // 保存到本地存储
                    }
                    fileInput.value = ''; // 清空文件输入框
                    showAlert(`成功导入 ${files.length} 个文件，共导入 ${totalImportedCount} 个任务`);
                }
            } catch (error) {
                console.error(`导入文件 "${file.name}" 时出错:`, error);
                processedFiles++;
                
                // 即使某个文件出错，也要继续处理其他文件
                if (processedFiles === files.length) {
                    if (typeof renderTasks === 'function') {
                        // 应用筛选条件以更新任务列表
                        applyFilters();
                    }
                    if (typeof updateStats === 'function') {
                        updateStats();
                    }
                    if (typeof saveTasksToStorage === 'function') {
                        saveTasksToStorage(); // 保存到本地存储
                    }
                    fileInput.value = ''; // 清空文件输入框
                    showAlert(`导入完成，成功导入 ${totalImportedCount} 个任务，部分文件导入失败`);
                }
            }
        };
        
        reader.onerror = function() {
            console.error(`读取文件 "${file.name}" 时出错`);
            processedFiles++;
            
            // 即使某个文件出错，也要继续处理其他文件
            if (processedFiles === files.length) {
                if (typeof renderTasks === 'function') {
                    // 应用筛选条件以更新任务列表
                    applyFilters();
                }
                if (typeof updateStats === 'function') {
                    updateStats();
                }
                if (typeof saveTasksToStorage === 'function') {
                    saveTasksToStorage(); // 保存到本地存储
                }
                fileInput.value = ''; // 清空文件输入框
                showAlert(`导入完成，成功导入 ${totalImportedCount} 个任务，部分文件读取出错`);
            }
        };
        
        reader.readAsText(file, 'UTF-8');
    }
}

// 解析文件内容并创建任务，添加fileDate参数
function parseTasksFromFile(content, fileDate) {
    // 确保tasks变量可用
    if (typeof tasks === 'undefined') {
        window.tasks = [];
    }
    
    const lines = content.split('\n');
    let importedCount = 0;
    let lastParentId = null; // 用于跟踪上一个主任务的ID
    let prefixTitle = ''; // 用于存储总纲式文字前缀
    
    for (let i = 0; i < lines.length; i++) {
        const line = lines[i].trim();
        if (!line) continue; // 跳过空行
        
        try {
            // 支持多种格式解析
            let task;
            
            // 检查是否为子任务格式 (例如: "1)" 或 "1、" 或 "a)" 或 "-")
            const subtaskMatch = line.match(/^(\d+[\.、]|\w\.?|-)\s*(.*)/);
            let isSubtask = false;
            let subtaskTitle = line;
            let subtaskPrefix = ''; // 子任务的序号前缀
            
            if (subtaskMatch) {
                // 判断是否为子任务格式
                subtaskPrefix = subtaskMatch[1];
                subtaskTitle = subtaskMatch[2];
                
                // 检查是否为子任务标识符 (如 1), 1、, 2), 2. , a), b), - 等)
                if (/^(\d+[\.、]|\w|-)$/.test(subtaskPrefix)) {
                    isSubtask = true;
                }
            } else {
                // 如果没有数字标识，则作为总纲式文字前缀处理
                prefixTitle = line;
                continue; // 跳过这一行，不作为任务导入
            }
            
            // 确保序号始终在标题前面
            if (isSubtask) {
                // 如果有前缀标题，则将其作为总纲式文字前缀处理
                if (prefixTitle) {
                    // 如果前缀标题已包含冒号，则不额外添加冒号
                    const separator = prefixTitle.endsWith('：') || prefixTitle.endsWith(':') ? '' : '：';
                    subtaskTitle = `${subtaskPrefix}${subtaskPrefix.endsWith('、') ? '' : '、'}${prefixTitle}${separator}${subtaskTitle}`;
                } else {
                    // 如果没有前缀标题，直接将序号放在标题前面
                    subtaskTitle = `${subtaskPrefix}${subtaskPrefix.endsWith('、') ? '' : '、'}${subtaskTitle}`;
                }
            }
            
            // 检查是否为制表符分隔格式（新的TXT导出格式）
            if (line.includes('\t')) {
                const parts = line.split('\t');
                // 如果是子任务，则关联到上一个主任务
                const parentId = isSubtask ? lastParentId : null;
                
                // 获取截止日期并检查是否已过期
                const taskDate = parts[3] || fileDate || '';
                let isCompleted = parts[5] === '已完成';
                
                // 如果截止日期已过且未明确设置为完成状态，则设置为完成状态
                if (taskDate && !isCompleted) {
                    const currentDate = new Date();
                    const dueDate = new Date(taskDate);
                    if (dueDate < currentDate) {
                        isCompleted = true;
                    }
                }
                
                task = {
                    id: generateUniqueId(), // 使用唯一ID生成函数
                    title: (isSubtask ? subtaskTitle : parts[0]) || '',
                    description: parts[1] || '',
                    priority: parts[2] || 'medium',
                    date: taskDate,
                    time: parts[4] || '',  // 提醒时间
                    completed: isCompleted,
                    createdAt: parts[6] ? new Date(parts[6]) : new Date(),
                    parentId: parentId // 设置父任务ID
                };
                
                // 验证优先级
                if (!['high', 'medium', 'low'].includes(task.priority)) {
                    task.priority = 'medium';
                }
                
                // 如果不是子任务，则更新lastParentId
                if (!isSubtask && task.title) {
                    lastParentId = task.id;
                }
            }
            // 格式1: 简单格式 - 任务标题
            else if (!line.includes('|') && !line.includes(',')) {
                // 如果是子任务，则关联到上一个主任务
                const parentId = isSubtask ? lastParentId : null;
                
                // 获取截止日期并检查是否已过期
                const taskDate = fileDate || '';
                let isCompleted = false;
                
                // 如果截止日期已过，则设置为完成状态
                if (taskDate) {
                    const currentDate = new Date();
                    const dueDate = new Date(taskDate);
                    if (dueDate < currentDate) {
                        isCompleted = true;
                    }
                }
                
                task = {
                    id: generateUniqueId(), // 使用唯一ID生成函数
                    title: isSubtask ? subtaskTitle : line,
                    description: '',
                    priority: 'medium',
                    date: taskDate,
                    time: '',
                    completed: isCompleted,
                    createdAt: new Date(),
                    parentId: parentId // 设置父任务ID
                };
                
                // 如果不是子任务，则更新lastParentId
                if (!isSubtask && task.title) {
                    lastParentId = task.id;
                }
            } 
            // 格式2: 分隔符格式 - 标题|描述|优先级|日期|时间|完成状态
            else if (line.includes('|')) {
                const parts = line.split('|');
                // 如果是子任务，则关联到上一个主任务
                const parentId = isSubtask ? lastParentId : null;
                
                // 获取截止日期并检查是否已过期
                const taskDate = parts[3] || fileDate || '';
                let isCompleted = parts[5] === 'true' || parts[5] === '已完成';
                
                // 如果截止日期已过且未明确设置为完成状态，则设置为完成状态
                if (taskDate && !isCompleted) {
                    const currentDate = new Date();
                    const dueDate = new Date(taskDate);
                    if (dueDate < currentDate) {
                        isCompleted = true;
                    }
                }
                
                task = {
                    id: generateUniqueId(), // 使用唯一ID生成函数
                    title: (isSubtask ? subtaskTitle : parts[0]) || '',
                    description: parts[1] || '',
                    priority: parts[2] || 'medium',
                    date: taskDate,
                    time: parts[4] || '',  // 提醒时间
                    completed: isCompleted,
                    createdAt: new Date(),
                    parentId: parentId // 设置父任务ID
                };
                
                // 验证优先级
                if (!['high', 'medium', 'low'].includes(task.priority)) {
                    task.priority = 'medium';
                }
                
                // 如果不是子任务，则更新lastParentId
                if (!isSubtask && task.title) {
                    lastParentId = task.id;
                }
            }
            // 格式3: CSV格式 - 标题,描述,优先级,日期,时间,完成状态
            else if (line.includes(',')) {
                const parts = line.split(',');
                // 如果是子任务，则关联到上一个主任务
                const parentId = isSubtask ? lastParentId : null;
                
                // 获取截止日期并检查是否已过期
                const taskDate = parts[3] || fileDate || '';
                let isCompleted = parts[5] === 'true' || parts[5] === '已完成';
                
                // 如果截止日期已过且未明确设置为完成状态，则设置为完成状态
                if (taskDate && !isCompleted) {
                    const currentDate = new Date();
                    const dueDate = new Date(taskDate);
                    if (dueDate < currentDate) {
                        isCompleted = true;
                    }
                }
                
                task = {
                    id: generateUniqueId(), // 使用唯一ID生成函数
                    title: (isSubtask ? subtaskTitle : parts[0]) || '',
                    description: parts[1] || '',
                    priority: parts[2] || 'medium',
                    date: taskDate,
                    time: parts[4] || '',  // 提醒时间
                    completed: isCompleted,
                    createdAt: new Date(),
                    parentId: parentId // 设置父任务ID
                };
                
                // 验证优先级
                if (!['high', 'medium', 'low'].includes(task.priority)) {
                    task.priority = 'medium';
                }
                
                // 如果不是子任务，则更新lastParentId
                if (!isSubtask && task.title) {
                    lastParentId = task.id;
                }
            }
            
            if (task && task.title) {
                tasks.unshift(task);
                importedCount++;
            }
        } catch (error) {
            console.error(`解析第${i+1}行时出错:`, error);
        }
    }
    
    // 重新排序任务，确保父任务在子任务之前
    tasks.sort((a, b) => a.id - b.id);
    
    return importedCount;
}

// 生成唯一ID的函数
function generateUniqueId() {
    // 使用时间戳+随机数确保ID唯一性
    return Date.now() + Math.floor(Math.random() * 1000000);
}

// 导出为CSV
function exportToCSV() {
    // 确保tasks变量可用
    if (typeof tasks === 'undefined' || tasks.length === 0) {
        showAlert('没有任务可以导出');
        return;
    }

    // 按ID排序，确保父任务在子任务之前
    const sortedTasks = [...tasks].sort((a, b) => a.id - b.id);
    
    // 将任务分为父任务和子任务
    const parentTasks = sortedTasks.filter(task => !task.parentId);
    const childTasks = sortedTasks.filter(task => task.parentId);
    
    // 创建子任务映射
    const childMap = {};
    childTasks.forEach(child => {
        if (!childMap[child.parentId]) {
            childMap[child.parentId] = [];
        }
        childMap[child.parentId].push(child);
    });

    // 定义CSV表头
    const headers = ['任务名称', '任务描述', '优先级', '截止日期', '提醒时间', '完成状态', '创建时间'];
    const rows = [];
    
    // 构建CSV行数据
    parentTasks.forEach(parentTask => {
        // 检查是否有子任务
        const hasChildren = childMap[parentTask.id] && childMap[parentTask.id].length > 0;
        // 如果有子任务，在标题前添加[父]标识
        const displayTitle = hasChildren ? `[父] ${parentTask.title}` : parentTask.title;
        
        // 添加父任务
        rows.push([
            displayTitle,
            parentTask.description || '',
            parentTask.priority === 'high' ? '高' : parentTask.priority === 'medium' ? '中' : '低',
            parentTask.date || '',
            parentTask.time || '',
            parentTask.completed ? '已完成' : '未完成',
            parentTask.createdAt ? new Date(parentTask.createdAt).toLocaleString() : ''
        ]);
        
        // 添加子任务
        const children = childMap[parentTask.id] || [];
        children.forEach((child, index) => {
            // 使用 "数字)" 格式表示子任务
            const childTitle = `${index + 1}) ${child.title}`;
            rows.push([
                childTitle,
                child.description || '',
                child.priority === 'high' ? '高' : child.priority === 'medium' ? '中' : '低',
                child.date || '',
                child.time || '',
                child.completed ? '已完成' : '未完成',
                child.createdAt ? new Date(child.createdAt).toLocaleString() : ''
            ]);
        });
    });

    // 构建CSV内容
    let csvContent = '\uFEFF' + headers.join(',') + '\n'; // 添加BOM以支持中文
    rows.forEach(row => {
        csvContent += row.map(field => `"${String(field).replace(/"/g, '""')}"`).join(',') + '\n';
    });

    // 创建下载链接，使用年月日格式作为文件名
    const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const now = new Date();
    const fileName = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}.csv`;

    const link = document.createElement('a');
    link.setAttribute('href', url);
    link.setAttribute('download', fileName);
    link.style.visibility = 'hidden';

    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    
    // 导出图表
    exportCharts();
}

// 导出为TXT
function exportToTXT() {
    // 确保tasks变量可用
    if (typeof tasks === 'undefined' || tasks.length === 0) {
        showAlert('没有任务可以导出');
        return;
    }

    // 按ID排序，确保父任务在子任务之前
    const sortedTasks = [...tasks].sort((a, b) => a.id - b.id);
    
    // 将任务分为父任务和子任务
    const parentTasks = sortedTasks.filter(task => !task.parentId);
    const childTasks = sortedTasks.filter(task => task.parentId);
    
    // 创建子任务映射
    const childMap = {};
    childTasks.forEach(child => {
        if (!childMap[child.parentId]) {
            childMap[child.parentId] = [];
        }
        childMap[child.parentId].push(child);
    });

    // 构建TXT内容，使用制表符分隔
    let txtContent = '';
    
    parentTasks.forEach(parentTask => {
        // 检查是否有子任务
        const hasChildren = childMap[parentTask.id] && childMap[parentTask.id].length > 0;
        // 如果有子任务，在标题前添加[父]标识
        const displayTitle = hasChildren ? `[父] ${parentTask.title}` : parentTask.title;
        
        // 添加父任务
        txtContent += `${displayTitle}\t${parentTask.description || ''}\t${parentTask.priority}\t${parentTask.date || ''}\t${parentTask.time || ''}\t${parentTask.completed ? '已完成' : '未完成'}\t${parentTask.createdAt ? parentTask.createdAt.toISOString() : ''}\n`;
        
        // 添加子任务（以子任务格式）
        const children = childMap[parentTask.id] || [];
        children.forEach((child, index) => {
            // 使用 "数字)" 格式表示子任务
            const childTitle = `${index + 1}) ${child.title}`;
            txtContent += `${childTitle}\t${child.description || ''}\t${child.priority}\t${child.date || ''}\t${child.time || ''}\t${child.completed ? '已完成' : '未完成'}\t${child.createdAt ? child.createdAt.toISOString() : ''}\n`;
        });
    });

    // 创建下载链接，使用年月日格式作为文件名
    const blob = new Blob([txtContent], { type: 'text/plain;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const now = new Date();
    const fileName = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}.txt`;

    const link = document.createElement('a');
    link.setAttribute('href', url);
    link.setAttribute('download', fileName);
    link.style.visibility = 'hidden';

    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    
    // 导出图表
    exportCharts();
}

// 导出图表
function exportCharts() {
    // 确保tasks变量可用
    if (typeof tasks === 'undefined' || tasks.length === 0) {
        showAlert('没有数据可以导出图表');
        return;
    }

    // 确保图表容器是可见的
    const chartsContainer = document.getElementById('charts-container');
    const wasHidden = chartsContainer.style.display === 'none';
    
    // 如果图表容器是隐藏的，临时显示它以便截图
    if (wasHidden) {
        chartsContainer.style.display = 'block';
        // 重新渲染图表以确保它们正确显示
        if (typeof renderCharts === 'function') {
            renderCharts();
        }
    }

    // 等待一帧以确保图表完全渲染
    setTimeout(() => {
        // 创建一个包含所有图表的画布
        const chartContainer = document.querySelector('.chart-wrapper');
        const containerRect = chartContainer.getBoundingClientRect();
        
        // 创建一个足够大的画布来容纳所有图表
        const canvas = document.createElement('canvas');
        const ctx = canvas.getContext('2d');
        
        // 设置画布尺寸，为每个图表留出足够空间和边距
        const chartWidth = 350;   // 每个图表的宽度
        const chartHeight = 300;  // 每个图表的高度
        const margin = 40;        // 图表之间的间距
        const titleHeight = 40;   // 标题高度
        
        // 设置画布总尺寸 (2行 x 2列布局 + 顶部统计信息区域)
        canvas.width = (chartWidth * 2) + (margin * 3); // 两个图表宽度 + 3个边距
        canvas.height = (chartHeight + titleHeight) * 2 + margin * 3 + 100; // 两行图表+标题 + 间距 + 统计信息区域高度
        
        // 设置背景色
        ctx.fillStyle = '#ffffff';
        ctx.fillRect(0, 0, canvas.width, canvas.height);
        
        // 绘制任务统计数据
        const total = tasks.length;
        const completed = tasks.filter(t => t.completed).length;
        const pending = total - completed;
        
        // 绘制统计信息标题
        ctx.fillStyle = '#2c3e50';
        ctx.font = 'bold 20px Microsoft YaHei, Arial, sans-serif';
        ctx.textAlign = 'center';
        ctx.fillText('任务统计数据', canvas.width / 2, 30);
        
        // 绘制统计数据
        ctx.font = '16px Microsoft YaHei, Arial, sans-serif';
        ctx.textAlign = 'center';
        
        // 绘制三个统计项
        const statY = 60;
        const statSpacing = canvas.width / 4;
        
        // 总任务数
        ctx.fillStyle = '#3498db';
        ctx.fillText(`总任务: ${total}`, statSpacing, statY);
        
        // 待完成任务数
        ctx.fillStyle = '#f39c12';
        ctx.fillText(`待完成: ${pending}`, statSpacing * 2, statY);
        
        // 已完成任务数
        ctx.fillStyle = '#27ae60';
        ctx.fillText(`已完成: ${completed}`, statSpacing * 3, statY);
        
        // 获取所有图表canvas元素
        const chartCanvases = document.querySelectorAll('.chart-item canvas');
        const chartTitles = ['任务按优先级分布', '任务按完成状态分布', '任务按日期分布'];
        
        // 绘制每个图表到新画布上
        for (let i = 0; i < chartCanvases.length; i++) {
            if (chartCanvases[i]) {
                // 计算图表位置 (2行x2列网格)
                const row = Math.floor(i / 2);
                const col = i % 2;
                
                // 计算x和y坐标 (需要考虑统计信息区域的高度)
                const x = margin + col * (chartWidth + margin);
                const y = 100 + margin + row * (chartHeight + titleHeight + margin) + titleHeight;
                
                // 绘制标题
                ctx.fillStyle = '#2c3e50';
                ctx.font = 'bold 18px Microsoft YaHei, Arial, sans-serif';
                ctx.textAlign = 'center';
                ctx.fillText(chartTitles[i], x + chartWidth/2, y - 10);
                
                // 绘制图表
                ctx.drawImage(
                    chartCanvases[i], 
                    x, 
                    y, 
                    chartWidth, 
                    chartHeight
                );
            }
        }
        
        // 添加导出时间水印
        const now = new Date();
        const dateString = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`;
        ctx.fillStyle = '#95a5a6';
        ctx.font = '14px Microsoft YaHei, Arial, sans-serif';
        ctx.textAlign = 'right';
        ctx.fillText(`导出时间: ${dateString}`, canvas.width - 20, canvas.height - 10);
        
        // 导出合并后的图表图像
        canvas.toBlob((blob) => {
            const url = URL.createObjectURL(blob);
            const fileName = `${dateString}-charts.png`;
            
            const link = document.createElement('a');
            link.setAttribute('href', url);
            link.setAttribute('download', fileName);
            link.style.visibility = 'hidden';
            
            document.body.appendChild(link);
            link.click();
            document.body.removeChild(link);
            
            // 如果之前是隐藏的，恢复隐藏状态
            if (wasHidden) {
                chartsContainer.style.display = 'none';
            }
        });
    }, 100);
}

// 自定义提示框函数
function showAlert(message, callback) {
    // 创建提示框元素
    const alertModal = document.createElement('div');
    alertModal.className = 'alert-modal';
    alertModal.innerHTML = `
        <div class="alert-modal-content">
            <div class="alert-modal-header">
                <h3>提示</h3>
            </div>
            <div class="alert-modal-body">
                <div class="alert-modal-message">${message}</div>
                <div class="alert-modal-actions">
                    <button class="alert-modal-btn confirm">确定</button>
                </div>
            </div>
        </div>
    `;
    
    // 添加到页面
    document.body.appendChild(alertModal);
    
    // 确定按钮事件
    const confirmBtn = alertModal.querySelector('.alert-modal-btn.confirm');
    confirmBtn.addEventListener('click', function() {
        document.body.removeChild(alertModal);
        if (callback && typeof callback === 'function') {
            callback();
        }
    });
    
    // 点击背景关闭
    alertModal.addEventListener('click', function(e) {
        if (e.target === alertModal) {
            document.body.removeChild(alertModal);
        }
    });
}