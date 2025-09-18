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

// 自定义确认框函数
function showConfirm(message, callback) {
    // 创建确认框元素
    const confirmModal = document.createElement('div');
    confirmModal.className = 'confirm-modal';
    confirmModal.innerHTML = `
        <div class="confirm-modal-content">
            <div class="confirm-modal-header">
                <h3>确认</h3>
            </div>
            <div class="confirm-modal-body">
                <div class="confirm-modal-message">${message}</div>
                <div class="confirm-modal-actions">
                    <button class="confirm-modal-btn cancel">取消</button>
                    <button class="confirm-modal-btn confirm">确定</button>
                </div>
            </div>
        </div>
    `;
    
    // 添加到页面
    document.body.appendChild(confirmModal);
    
    // 取消按钮事件
    const cancelBtn = confirmModal.querySelector('.confirm-modal-btn.cancel');
    cancelBtn.addEventListener('click', function() {
        document.body.removeChild(confirmModal);
    });
    
    // 确定按钮事件
    const confirmBtn = confirmModal.querySelector('.confirm-modal-btn.confirm');
    confirmBtn.addEventListener('click', function() {
        document.body.removeChild(confirmModal);
        if (callback && typeof callback === 'function') {
            callback();
        }
    });
    
    // 点击背景关闭
    confirmModal.addEventListener('click', function(e) {
        if (e.target === confirmModal) {
            document.body.removeChild(confirmModal);
        }
    });
}
// 任务管理功能
let tasks = [];
let currentPriority = 'medium';
let filteredTasks = []; // 用于存储筛选后的任务
let currentFilters = {
    search: '',
    priority: 'all',
    status: 'all',
    startDate: '',
    endDate: ''
};

// 本地存储键名
const STORAGE_KEY = 'todoManagerTasks';
const GUIDE_KEY = 'todoManagerGuideCompleted';

// 引导步骤
const GUIDE_STEPS = [
    {
        element: '#task-title',
        title: '任务名称',
        description: '请输入任务的名称，这是必填项',
        position: 'bottom',
        condition: () => true,
        action: 'input'
    },
    {
        element: '#task-description',
        title: '任务描述',
        description: '可选：添加任务的详细描述',
        position: 'bottom',
        condition: () => true,
        action: 'input'
    },
    {
        element: '.priority-selector',
        title: '任务优先级',
        description: '选择任务的优先级：高、中、低',
        position: 'bottom',
        condition: () => true,
        action: 'click'
    },
    {
        element: '#task-date',
        title: '截止日期',
        description: '可选：设置任务的截止日期',
        position: 'bottom',
        condition: () => true,
        action: 'input'
    },
    {
        element: '#task-time',
        title: '提醒时间',
        description: '可选：设置任务的提醒时间',
        position: 'bottom',
        condition: () => true,
        action: 'input'
    },
    {
        element: '.add-btn',
        title: '添加任务',
        description: '点击此按钮将任务添加到列表中',
        position: 'bottom',
        condition: () => true,
        action: 'click'
    },
    {
        element: '.task-item .complete-btn',
        title: '标记任务完成',
        description: '点击此按钮可将任务标记为已完成状态',
        position: 'bottom',
        condition: () => document.querySelectorAll('.task-item').length > 0,
        action: 'click'
    },
    {
        element: '.task-item .delete-btn',
        title: '删除任务',
        description: '点击此按钮可删除不需要的任务',
        position: 'bottom',
        condition: () => document.querySelectorAll('.task-item').length > 0,
        action: 'click'
    },
    {
        element: '#search-input',
        title: '搜索任务',
        description: '输入关键词搜索任务',
        position: 'bottom',
        condition: () => document.querySelectorAll('.task-item').length > 0,
        action: 'input'
    },
    {
        element: '.filter-btn.apply',
        title: '应用筛选',
        description: '点击此按钮应用筛选条件',
        position: 'bottom',
        condition: () => document.querySelectorAll('.task-item').length > 0,
        action: 'click'
    },
    {
        element: '#import-file',
        title: '导入任务文件',
        description: '选择TXT格式的任务文件进行导入',
        position: 'bottom',
        condition: () => document.querySelectorAll('.task-item').length > 0,
        action: 'input'
    },
    {
        element: '.btn[onclick="importTasksFromFile()"]',
        title: '从文件导入',
        description: '点击此按钮从文件导入任务',
        position: 'bottom',
        condition: () => document.querySelectorAll('.task-item').length > 0,
        action: 'click'
    },
    {
        element: '.btn[onclick="exportAllTasks()"]',
        title: '导出所有任务',
        description: '点击此按钮将所有任务导出为JSON文件',
        position: 'bottom',
        condition: () => document.querySelectorAll('.task-item').length > 0,
        action: 'click'
    },
    {
        element: '.btn[onclick="toggleCharts()"]',
        title: '切换图表',
        description: '点击此按钮查看任务统计图表',
        position: 'bottom',
        condition: () => document.querySelectorAll('.task-item').length > 0,
        action: 'click'
    },
    {
        element: '.help-btn',
        title: '使用帮助',
        description: '点击此按钮查看详细的使用说明',
        position: 'bottom',
        condition: () => true,
        action: 'click'
    }
];

let currentGuideStep = 0;
let guideInteracted = false; // 标记用户是否与当前步骤交互过

// 从本地存储加载任务
function loadTasksFromStorage() {
    try {
        const storedTasks = localStorage.getItem(STORAGE_KEY);
        if (storedTasks) {
            tasks = JSON.parse(storedTasks);
            // 将日期字符串转换为Date对象
            tasks.forEach(task => {
                if (task.createdAt && typeof task.createdAt === 'string') {
                    task.createdAt = new Date(task.createdAt);
                }
            });
        }
    } catch (error) {
        console.error('从本地存储加载任务时出错:', error);
        tasks = [];
    }
}

// 将任务保存到本地存储
function saveTasksToStorage() {
    try {
        localStorage.setItem(STORAGE_KEY, JSON.stringify(tasks));
    } catch (error) {
        console.error('保存任务到本地存储时出错:', error);
    }
}

// 检查是否需要显示引导
function checkAndShowGuide() {
    const guideCompleted = localStorage.getItem(GUIDE_KEY);
    if (!guideCompleted) {
        // 延迟显示引导，确保页面元素已加载
        setTimeout(() => {
            showDynamicGuide(0);
        }, 1000);
    }
}

// 显示动态引导
function showDynamicGuide(step) {
    // 隐藏之前的引导
    hideDynamicGuide();
    
    // 检查是否已完成所有引导步骤
    if (step >= GUIDE_STEPS.length) {
        finishGuide();
        return;
    }
    
    currentGuideStep = step;
    const guideStep = GUIDE_STEPS[step];
    
    // 检查条件（如果有的话）
    if (guideStep.condition && !guideStep.condition()) {
        // 如果条件不满足，直接进入下一步
        showDynamicGuide(step + 1);
        return;
    }
    
    // 获取目标元素
    const targetElement = document.querySelector(guideStep.element);
    if (!targetElement) {
        // 如果找不到元素，直接进入下一步
        showDynamicGuide(step + 1);
        return;
    }
    
    // 重置交互状态
    guideInteracted = false;
    
    // 高亮目标元素
    targetElement.classList.add('guide-highlight');
    
    // 添加事件监听器以检测用户交互
    if (guideStep.action === 'click') {
        targetElement.addEventListener('click', handleGuideInteraction, { once: true });
    } else if (guideStep.action === 'input') {
        targetElement.addEventListener('input', handleGuideInteraction, { once: true });
        // 对于日期和时间输入，也监听change事件
        if (targetElement.type === 'date' || targetElement.type === 'time') {
            targetElement.addEventListener('change', handleGuideInteraction, { once: true });
        }
    }
    
    // 获取目标元素位置
    const rect = targetElement.getBoundingClientRect();
    const guide = document.getElementById('dynamic-guide');
    
    // 设置引导内容
    document.getElementById('guide-title').textContent = guideStep.title;
    document.getElementById('guide-description').textContent = guideStep.description;
    
    // 设置按钮文本和可见性
    const prevBtn = document.getElementById('guide-prev-btn');
    const nextBtn = document.getElementById('guide-next-btn');
    const skipBtn = document.getElementById('guide-skip-btn');
    
    prevBtn.style.display = step > 0 ? 'block' : 'none';
    nextBtn.textContent = step === GUIDE_STEPS.length - 1 ? '完成' : '下一步';
    
    // 绑定按钮事件
    prevBtn.onclick = () => showDynamicGuide(step - 1);
    nextBtn.onclick = () => {
        // 对于第一步（任务名称输入），需要特殊验证
        if (step === 0) {
            const taskTitle = document.getElementById('task-title').value.trim();
            if (taskTitle.length > 0) {
                showDynamicGuide(step + 1);
            } else {
                showAlert('请输入任务名称！');
            }
        } else if (guideInteracted || step === 0) {
            showDynamicGuide(step + 1);
        } else {
            showAlert('请先完成当前步骤的操作！');
        }
    };
    
    // 跳过引导功能
    if (skipBtn) {
        skipBtn.onclick = () => {
            showConfirm('确定要跳过引导吗？您可以稍后通过帮助按钮查看使用说明。', () => {
                finishGuide();
            });
        };
    }
    
    // 计算引导框位置
    let top, left;
    guide.className = 'dynamic-guide ' + guideStep.position;
    
    switch (guideStep.position) {
        case 'top':
            top = rect.top - guide.offsetHeight - 20;
            left = rect.left + rect.width / 2 - guide.offsetWidth / 2;
            break;
        case 'bottom':
            top = rect.bottom + 20;
            left = rect.left + rect.width / 2 - guide.offsetWidth / 2;
            break;
        case 'left':
            top = rect.top + rect.height / 2 - guide.offsetHeight / 2;
            left = rect.left - guide.offsetWidth - 20;
            break;
        case 'right':
            top = rect.top + rect.height / 2 - guide.offsetHeight / 2;
            left = rect.right + 20;
            break;
        default:
            top = rect.bottom + 20;
            left = rect.left + rect.width / 2 - guide.offsetWidth / 2;
    }
    
    // 确保引导框在视窗内
    if (left < 10) left = 10;
    if (top < 10) top = 10;
    if (left + guide.offsetWidth > window.innerWidth - 10) {
        left = window.innerWidth - guide.offsetWidth - 10;
    }
    if (top + guide.offsetHeight > window.innerHeight - 10) {
        top = window.innerHeight - guide.offsetHeight - 10;
    }
    
    // 设置引导框位置
    guide.style.top = top + 'px';
    guide.style.left = left + 'px';
    guide.style.display = 'block';
    
    // 添加拖拽功能
    makeGuideDraggable(guide);
}

// 隐藏动态引导
function hideDynamicGuide() {
    document.getElementById('dynamic-guide').style.display = 'none';
    
    // 移除所有高亮
    document.querySelectorAll('.guide-highlight').forEach(el => {
        el.classList.remove('guide-highlight');
    });
}

// 处理引导交互
function handleGuideInteraction() {
    guideInteracted = true;
    // 不再自动进入下一步，用户需要手动点击"下一步"按钮
}

// 隐藏动态引导
function hideDynamicGuide() {
    document.getElementById('dynamic-guide').style.display = 'none';
    
    // 移除所有高亮
    document.querySelectorAll('.guide-highlight').forEach(el => {
        el.classList.remove('guide-highlight');
    });
}

// 完成引导
function finishGuide() {
    // 保存引导完成状态到本地存储
    localStorage.setItem(GUIDE_KEY, 'true');
    
    // 隐藏引导
    hideDynamicGuide();
    
    // 显示完成提示
    setTimeout(() => {
        showAlert('恭喜！您已完成快速入门引导。如果需要查看详细使用说明，可以点击页面右上角的"?"按钮。');
    }, 300);
}

// 使引导框可拖拽
function makeGuideDraggable(guideElement) {
    const header = document.getElementById('guide-header');
    let pos1 = 0, pos2 = 0, pos3 = 0, pos4 = 0;
    
    if (header) {
        // 如果有标题栏，则只能通过标题栏拖拽
        header.onmousedown = dragMouseDown;
    } else {
        // 否则整个元素都可以拖拽
        guideElement.onmousedown = dragMouseDown;
    }
    
    function dragMouseDown(e) {
        e = e || window.event;
        e.preventDefault();
        // 获取鼠标点击时的坐标
        pos3 = e.clientX;
        pos4 = e.clientY;
        document.onmouseup = closeDragElement;
        document.onmousemove = elementDrag;
    }
    
    function elementDrag(e) {
        e = e || window.event;
        e.preventDefault();
        // 计算鼠标移动的距离
        pos1 = pos3 - e.clientX;
        pos2 = pos4 - e.clientY;
        pos3 = e.clientX;
        pos4 = e.clientY;
        // 设置元素的新位置
        guideElement.style.top = (guideElement.offsetTop - pos2) + "px";
        guideElement.style.left = (guideElement.offsetLeft - pos1) + "px";
    }
    
    function closeDragElement() {
        // 停止移动元素
        document.onmouseup = null;
        document.onmousemove = null;
    }
}

// 设置引导事件监听器
function setupGuideEventListeners() {
    // 任务标题输入框
    const guideTitleInput = document.getElementById('guide-task-title');
    if (guideTitleInput) {
        guideTitleInput.addEventListener('input', function() {
            document.getElementById('task-title').value = this.value;
        });
    }
    
    // 任务描述输入框
    const guideDescriptionInput = document.getElementById('guide-task-description');
    if (guideDescriptionInput) {
        guideDescriptionInput.addEventListener('input', function() {
            document.getElementById('task-description').value = this.value;
        });
    }
    
    // 优先级按钮
    const guidePriorityBtns = document.querySelectorAll('.guide-priority-btn');
    guidePriorityBtns.forEach(btn => {
        btn.addEventListener('click', function() {
            // 更新引导中的按钮状态
            document.querySelectorAll('.guide-priority-btn').forEach(b => b.classList.remove('active'));
            this.classList.add('active');
            
            // 更新实际表单中的按钮状态
            const priority = this.dataset.priority;
            document.querySelectorAll('.priority-btn').forEach(b => {
                b.classList.remove('active');
                if (b.dataset.priority === priority) {
                    b.classList.add('active');
                }
            });
            
            currentPriority = priority;
        });
    });
    
    // 截止日期输入框
    const guideDateInput = document.getElementById('guide-task-date');
    if (guideDateInput) {
        guideDateInput.addEventListener('change', function() {
            document.getElementById('task-date').value = this.value;
        });
    }
    
    // 提醒时间输入框
    const guideTimeInput = document.getElementById('guide-task-time');
    if (guideTimeInput) {
        guideTimeInput.addEventListener('change', function() {
            document.getElementById('task-time').value = this.value;
        });
    }
    
    // 添加任务按钮
    const guideAddBtn = document.querySelector('#add-highlight .add-btn');
    if (guideAddBtn) {
        guideAddBtn.addEventListener('click', function(e) {
            e.preventDefault();
            addTask();
            // 添加任务后自动进入下一步
            checkAndNext(6, 7); // 第6步是添加任务，7是标记完成
        });
    }
    
    // 标记完成按钮示例
    const guideCompleteBtn = document.querySelector('#complete-highlight .complete-btn');
    if (guideCompleteBtn) {
        guideCompleteBtn.addEventListener('click', function() {
            // 查找实际任务列表中的第一个任务并标记完成
            if (tasks.length > 0) {
                toggleComplete(tasks[0].id);
            }
            // 自动进入下一步
            checkAndNext(7, 8); // 第7步是标记完成，8是筛选功能
        });
    }
    
    // 筛选输入框
    const guideSearchInput = document.querySelector('#filter-highlight .search-input');
    if (guideSearchInput) {
        guideSearchInput.addEventListener('input', function() {
            document.getElementById('search-input').value = this.value;
            currentFilters.search = this.value.trim();
        });
    }
    
    // 筛选应用按钮
    const guideApplyBtn = document.querySelector('#filter-highlight .apply-btn');
    if (guideApplyBtn) {
        guideApplyBtn.addEventListener('click', function() {
            applyFilters();
        });
    }
}

// 检查步骤并进入下一步
function checkAndNext(currentStep, nextStep) {
    let isValid = true;
    
    // 根据当前步骤检查是否完成必要操作
    switch(currentStep) {
        case 1: // 任务标题
            const titleValue = document.getElementById('guide-task-title').value.trim();
            isValid = titleValue.length > 0;
            break;
        case 2: // 任务描述
            // 任务描述是可选的，所以总是有效
            break;
        case 3: // 优先级
            // 优先级在点击时已经更新，所以总是有效
            break;
        case 4: // 截止日期
            // 日期是可选的，所以总是有效
            break;
        case 5: // 提醒时间
            // 时间是可选的，所以总是有效
            break;
        case 6: // 添加任务
            // 检查是否已添加任务
            isValid = tasks.length > 0;
            break;
        case 7: // 标记完成
            // 检查是否有已完成的任务
            isValid = tasks.some(task => task.completed);
            break;
        case 8: // 筛选功能
            // 筛选功能使用是可选的，所以总是有效
            break;
    }
    
    if (isValid) {
        nextGuideStep(nextStep);
    } else {
        showAlert('请先完成当前步骤的操作！');
    }
}

// 初始化优先级按钮
document.addEventListener('DOMContentLoaded', function() {
    // 从本地存储加载任务
    loadTasksFromStorage();
    
    // 检查并显示引导
    checkAndShowGuide();
    
    // 优先级按钮切换
    document.querySelectorAll('.priority-btn').forEach(btn => {
        btn.addEventListener('click', function() {
            document.querySelectorAll('.priority-btn').forEach(b => b.classList.remove('active'));
            this.classList.add('active');
            currentPriority = this.dataset.priority;
        });
    });
    
    // 筛选优先级按钮事件
    document.querySelectorAll('.filter-priority-btn').forEach(btn => {
        btn.addEventListener('click', function() {
            document.querySelectorAll('.filter-priority-btn').forEach(b => b.classList.remove('active'));
            this.classList.add('active');
            currentFilters.priority = this.dataset.priority;
        });
    });
    
    // 筛选状态按钮事件
    document.querySelectorAll('.filter-status-btn').forEach(btn => {
        btn.addEventListener('click', function() {
            document.querySelectorAll('.filter-status-btn').forEach(b => b.classList.remove('active'));
            this.classList.add('active');
            currentFilters.status = this.dataset.status;
        });
    });
    
    // 搜索输入框事件
    document.getElementById('search-input').addEventListener('input', function() {
        currentFilters.search = this.value.trim();
    });
    
    // 时间范围筛选事件
    document.getElementById('filter-start-date').addEventListener('change', function() {
        currentFilters.startDate = this.value;
    });
    
    document.getElementById('filter-end-date').addEventListener('change', function() {
        currentFilters.endDate = this.value;
    });
    
    // 初始化筛选任务并更新统计
    filteredTasks = [...tasks];
    renderTasks(); // 确保在页面加载时渲染任务列表
    updateStats();
});

// 添加任务
function addTask() {
    const title = document.getElementById('task-title').value.trim();
    const description = document.getElementById('task-description').value.trim();
    const date = document.getElementById('task-date').value;
    const time = document.getElementById('task-time').value;

    if (!title) {
        showAlert('请输入任务名称！');
        return;
    }

    const task = {
        id: Date.now(),
        title,
        description,
        priority: currentPriority,
        date,
        time,
        completed: false,
        createdAt: new Date(),
        parentId: null // 添加parentId字段
    };

    tasks.unshift(task);
    saveTasksToStorage(); // 保存到本地存储
    applyFilters(); // 应用当前筛选条件
    clearInputs();
    updateStats();
}

// 清空输入框
function clearInputs() {
    document.getElementById('task-title').value = '';
    document.getElementById('task-description').value = '';
    document.getElementById('task-date').value = '';
    document.getElementById('task-time').value = '';
    currentPriority = 'medium';
    document.querySelectorAll('.priority-btn').forEach(b => b.classList.remove('active'));
    document.querySelector('[data-priority="medium"]').classList.add('active');
}

// 渲染任务列表
function renderTasks() {
    const taskList = document.getElementById('task-list');

    if (filteredTasks.length === 0) {
        taskList.innerHTML = '<div class="empty-state">暂无匹配的任务</div>';
        return;
    }

    // 按ID排序，确保父任务在子任务之前
    const sortedTasks = [...filteredTasks].sort((a, b) => a.id - b.id);
    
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

    taskList.innerHTML = parentTasks.map(task => {
        // 获取子任务
        const children = childMap[task.id] || [];
        
        let taskHtml = `
            <div class="task-item ${task.completed ? 'completed' : ''}" data-id="${task.id}">
                <div class="task-header">
                    <div class="task-title">
                        ${!task.completed ? '<span class="reminder-dot"></span>' : ''}
                        ${task.title}
                    </div>
                    <div class="priority-badge priority-${task.priority}">
                        ${task.priority === 'high' ? '高' : task.priority === 'medium' ? '中' : '低'}
                    </div>
                </div>
                <div class="task-meta">
                    ${task.description ? `<div class="meta-item"><span>📋</span> ${task.description}</div>` : ''}
                    ${task.date ? `<div class="meta-item"><span>📅</span> ${task.date}</div>` : ''}
                    ${task.time ? `<div class="meta-item"><span>⏰</span> ${task.time}</div>` : ''}
                </div>
        `;
        
        // 添加子任务显示
        if (children.length > 0) {
            taskHtml += `
                <div class="subtasks" style="margin-left: 20px; border-left: 2px solid #eee; padding-left: 10px;">
                    <div style="font-weight: bold; margin: 10px 0 5px 0; color: #666;">子任务:</div>
                    ${children.map(child => `
                        <div class="task-item ${child.completed ? 'completed' : ''}" data-id="${child.id}" style="margin-bottom: 8px; padding: 10px; background: #f9f9f9;">
                            <div class="task-header">
                                <div class="task-title">
                                    ${!child.completed ? '<span class="reminder-dot"></span>' : ''}
                                    ${child.title}
                                </div>
                                <div class="priority-badge priority-${child.priority}" style="font-size: 10px; padding: 1px 4px;">
                                    ${child.priority === 'high' ? '高' : child.priority === 'medium' ? '中' : '低'}
                                </div>
                            </div>
                            <div class="task-meta" style="font-size: 12px;">
                                ${child.description ? `<div class="meta-item"><span>📋</span> ${child.description}</div>` : ''}
                                ${child.date ? `<div class="meta-item"><span>📅</span> ${child.date}</div>` : ''}
                                ${child.time ? `<div class="meta-item"><span>⏰</span> ${child.time}</div>` : ''}
                            </div>
                            <div class="task-actions">
                                <button class="btn complete-btn" onclick="toggleComplete(${child.id})" style="padding: 4px 8px; font-size: 12px;">
                                    ${child.completed ? '取消完成' : '标记完成'}
                                </button>
                                <button class="btn" onclick="editTask(${child.id})" style="background: #f39c12; color: white; padding: 4px 8px; font-size: 12px;">编辑</button>
                                <button class="btn delete-btn" onclick="deleteTask(${child.id})" style="padding: 4px 8px; font-size: 12px;">删除</button>
                            </div>
                        </div>
                    `).join('')}
                </div>
            `;
        }
        
        taskHtml += `
                <div class="task-actions">
                    <button class="btn complete-btn" onclick="toggleComplete(${task.id})">
                        ${task.completed ? '取消完成' : '标记完成'}
                    </button>
                    <button class="btn" onclick="editTask(${task.id})" style="background: #f39c12; color: white;">编辑</button>
                    <button class="btn delete-btn" onclick="deleteTask(${task.id})">删除</button>
                </div>
            </div>
        `;
        
        return taskHtml;
    }).join('');
}

// 切换完成状态
function toggleComplete(id) {
    const task = tasks.find(t => t.id === id);
    if (task) {
        task.completed = !task.completed;
        
        // 如果是父任务，同时更新所有子任务的状态
        if (!task.parentId) {
            tasks.filter(t => t.parentId === id).forEach(child => {
                child.completed = task.completed;
            });
        }
        
        saveTasksToStorage(); // 保存到本地存储
        applyFilters(); // 应用当前筛选条件
        updateStats();
    }
}

// 删除任务
function deleteTask(id) {
    showConfirm('确定要删除这个任务吗？', function() {
        const task = tasks.find(t => t.id === id);
        if (task) {
            // 如果是父任务，同时删除所有子任务
            if (!task.parentId) {
                tasks = tasks.filter(t => t.parentId !== id);
            }
            
            // 删除任务本身
            tasks = tasks.filter(t => t.id !== id);
            
            saveTasksToStorage(); // 保存到本地存储
            applyFilters(); // 应用当前筛选条件
            updateStats();
        }
    });
}

// 编辑任务
function editTask(id) {
    const task = tasks.find(t => t.id === id);
    if (task) {
        // 填充编辑表单
        document.getElementById('task-title').value = task.title;
        document.getElementById('task-description').value = task.description || '';
        document.getElementById('task-date').value = task.date || '';
        document.getElementById('task-time').value = task.time || '';
        
        // 设置优先级按钮状态
        document.querySelectorAll('.priority-btn').forEach(btn => {
            btn.classList.remove('active');
            if (btn.dataset.priority === task.priority) {
                btn.classList.add('active');
            }
        });
        currentPriority = task.priority;
        
        // 创建更新按钮替换添加按钮
        const addButton = document.querySelector('.add-btn');
        addButton.textContent = '更新任务';
        addButton.onclick = function() {
            updateTask(id);
        };
        
        // 添加取消编辑按钮
        if (!document.getElementById('cancel-edit-btn')) {
            const cancelBtn = document.createElement('button');
            cancelBtn.id = 'cancel-edit-btn';
            cancelBtn.className = 'btn';
            cancelBtn.style.cssText = 'background: #95a5a6; color: white; width: 100%; margin-top: 10px;';
            cancelBtn.textContent = '取消编辑';
            cancelBtn.onclick = cancelEdit;
            addButton.parentNode.appendChild(cancelBtn);
        }
        
        // 滚动到表单顶部
        document.querySelector('.input-section').scrollIntoView({ behavior: 'smooth' });
    }
}

// 更新任务
function updateTask(id) {
    const task = tasks.find(t => t.id === id);
    if (task) {
        const title = document.getElementById('task-title').value.trim();
        const description = document.getElementById('task-description').value.trim();
        const date = document.getElementById('task-date').value;
        const time = document.getElementById('task-time').value;

        if (!title) {
            showAlert('请输入任务名称！');
            return;
        }

        // 更新任务信息
        task.title = title;
        task.description = description;
        task.priority = currentPriority;
        task.date = date;
        task.time = time;
        
        saveTasksToStorage(); // 保存到本地存储
        
        // 恢复添加按钮
        const addButton = document.querySelector('.add-btn');
        addButton.textContent = '添加任务';
        addButton.onclick = addTask;
        
        // 移除取消编辑按钮
        const cancelBtn = document.getElementById('cancel-edit-btn');
        if (cancelBtn) {
            cancelBtn.parentNode.removeChild(cancelBtn);
        }
        
        // 清空表单
        clearInputs();
        
        // 重新渲染任务列表
        applyFilters(); // 应用当前筛选条件
        updateStats();
    }
}

// 取消编辑
function cancelEdit() {
    // 恢复添加按钮
    const addButton = document.querySelector('.add-btn');
    addButton.textContent = '添加任务';
    addButton.onclick = addTask;
    
    // 移除取消编辑按钮
    const cancelBtn = document.getElementById('cancel-edit-btn');
    if (cancelBtn) {
        cancelBtn.parentNode.removeChild(cancelBtn);
    }
    
    // 清空表单
    clearInputs();
}

// 更新统计信息
function updateStats() {
    // 总任务数基于筛选后的结果
    const total = filteredTasks.length;
    const completed = filteredTasks.filter(t => t.completed).length;
    const pending = total - completed;

    document.getElementById('total-tasks').textContent = total;
    document.getElementById('pending-tasks').textContent = pending;
    document.getElementById('completed-tasks').textContent = completed;

    // 如果图表是显示状态，则更新图表
    const chartsContainer = document.getElementById('charts-container');
    if (chartsContainer && chartsContainer.style.display === 'block') {
        if (typeof renderCharts === 'function') {
            renderCharts();
        }
    }
}

// 应用筛选条件
function applyFilters() {
    filteredTasks = tasks.filter(task => {
        // 搜索筛选
        if (currentFilters.search) {
            const searchLower = currentFilters.search.toLowerCase();
            const titleMatch = task.title.toLowerCase().includes(searchLower);
            const descriptionMatch = task.description && task.description.toLowerCase().includes(searchLower);
            if (!titleMatch && !descriptionMatch) {
                return false;
            }
        }
        
        // 优先级筛选
        if (currentFilters.priority !== 'all' && task.priority !== currentFilters.priority) {
            return false;
        }
        
        // 状态筛选
        if (currentFilters.status !== 'all') {
            const isCompleted = task.completed;
            if (currentFilters.status === 'pending' && isCompleted) {
                return false;
            }
            if (currentFilters.status === 'completed' && !isCompleted) {
                return false;
            }
        }
        
        // 时间范围筛选
        if (currentFilters.startDate || currentFilters.endDate) {
            // 如果任务没有日期，则不匹配任何时间范围筛选
            if (!task.date) {
                return false;
            }
            
            const taskDate = new Date(task.date);
            
            if (currentFilters.startDate && taskDate < new Date(currentFilters.startDate)) {
                return false;
            }
            
            if (currentFilters.endDate) {
                const endDate = new Date(currentFilters.endDate);
                // 将结束日期设置为当天的结束时间
                endDate.setHours(23, 59, 59, 999);
                if (taskDate > endDate) {
                    return false;
                }
            }
        }
        
        return true;
    });
    
    renderTasks();
    updateStats(); // 更新统计信息
}

// 重置筛选条件
function resetFilters() {
    // 重置搜索框
    document.getElementById('search-input').value = '';
    currentFilters.search = '';
    
    // 重置优先级筛选
    document.querySelectorAll('.filter-priority-btn').forEach(btn => {
        btn.classList.remove('active');
    });
    document.querySelector('.filter-priority-btn[data-priority="all"]').classList.add('active');
    currentFilters.priority = 'all';
    
    // 重置状态筛选
    document.querySelectorAll('.filter-status-btn').forEach(btn => {
        btn.classList.remove('active');
    });
    document.querySelector('.filter-status-btn[data-status="all"]').classList.add('active');
    currentFilters.status = 'all';
    
    // 重置时间范围筛选
    document.getElementById('filter-start-date').value = '';
    document.getElementById('filter-end-date').value = '';
    currentFilters.startDate = '';
    currentFilters.endDate = '';
    
    // 显示所有任务
    filteredTasks = [...tasks];
    renderTasks();
    updateStats(); // 更新统计信息
}

// 切换筛选选项的显示/隐藏
function toggleFilterOptions() {
    const advancedFilters = document.getElementById('advanced-filters');
    const toggleIcon = document.querySelector('.toggle-icon');
    
    if (advancedFilters.style.display === 'none') {
        advancedFilters.style.display = 'block';
        toggleIcon.classList.add('rotated');
    } else {
        advancedFilters.style.display = 'none';
        toggleIcon.classList.remove('rotated');
    }
}

// 清空所有任务
function clearAllTasks() {
    showConfirm('确定要清空所有任务吗？此操作不可恢复！', function() {
        tasks = [];
        filteredTasks = [];
        saveTasksToStorage(); // 保存到本地存储
        renderTasks();
        updateStats();
    });
}

// 导出所有任务到文件
function exportAllTasks() {
    if (tasks.length === 0) {
        showAlert('没有任务可以导出');
        return;
    }
    
    const dataStr = JSON.stringify(tasks, null, 2);
    const dataBlob = new Blob([dataStr], {type: 'application/json'});
    
    const link = document.createElement('a');
    link.href = URL.createObjectURL(dataBlob);
    link.download = `tasks-export-${new Date().toISOString().slice(0, 10)}.json`;
    link.click();
}

// 从文件导入任务
function importTasksFromFile() {
    const input = document.createElement('input');
    input.type = 'file';
    input.accept = '.json';
    
    input.onchange = e => {
        const file = e.target.files[0];
        const reader = new FileReader();
        
        reader.onload = event => {
            try {
                const importedTasks = JSON.parse(event.target.result);
                if (Array.isArray(importedTasks)) {
                    // 合并任务，避免ID冲突
                    importedTasks.forEach(task => {
                        // 确保任务有ID
                        if (!task.id) {
                            task.id = Date.now() + Math.random();
                        }
                        
                        // 转换日期
                        if (task.createdAt && typeof task.createdAt === 'string') {
                            task.createdAt = new Date(task.createdAt);
                        }
                        
                        // 检查是否已存在相同ID的任务
                        const existingTaskIndex = tasks.findIndex(t => t.id === task.id);
                        if (existingTaskIndex >= 0) {
                            // 更新现有任务
                            tasks[existingTaskIndex] = task;
                        } else {
                            // 添加新任务
                            tasks.push(task);
                        }
                    });
                    
                    saveTasksToStorage(); // 保存到本地存储
                    filteredTasks = [...tasks];
                    renderTasks();
                    updateStats();
                    showAlert(`成功导入 ${importedTasks.length} 个任务`);
                } else {
                    showAlert('文件格式不正确');
                }
            } catch (error) {
                console.error('导入任务时出错:', error);
                showAlert('导入失败：文件格式不正确');
            }
        };
        
        reader.readAsText(file);
    };
    
    input.click();
}

// 切换帮助窗口的显示/隐藏
function toggleHelp() {
    const modal = document.getElementById('help-modal');
    if (modal.style.display === 'none' || modal.style.display === '') {
        modal.style.display = 'flex';
    } else {
        modal.style.display = 'none';
    }
}

// 引导提示功能
function nextGuideStep(step) {
    // 隐藏所有步骤
    document.querySelectorAll('.guide-step').forEach(step => {
        step.classList.remove('active');
    });
    
    // 显示指定步骤
    document.getElementById(`guide-step-${step}`).classList.add('active');
}

function finishGuide() {
    // 保存引导完成状态到本地存储
    localStorage.setItem(GUIDE_KEY, 'true');
    
    // 隐藏引导
    hideDynamicGuide();
    
    // 显示完成提示
    setTimeout(() => {
        showAlert('恭喜！您已完成快速入门引导。如果需要查看详细使用说明，可以点击页面右上角的"?"按钮。');
    }, 300);
}