// 图表管理功能
let chartStartDate = null;
let chartEndDate = null;
let priorityChartInstance = null;
let completionChartInstance = null;
let daysChartInstance = null;

// 切换图表显示/隐藏
function toggleCharts() {
    const chartsContainer = document.getElementById('charts-container');
    chartsContainer.style.display = chartsContainer.style.display === 'none' ? 'block' : 'none';
    if (chartsContainer.style.display === 'block') {
        // 初始化日期选择器
        const today = new Date();
        const nextWeek = new Date();
        nextWeek.setDate(today.getDate() + 7);
        
        document.getElementById('start-date').value = today.toISOString().split('T')[0];
        document.getElementById('end-date').value = nextWeek.toISOString().split('T')[0];
        
        chartStartDate = today.toISOString().split('T')[0];
        chartEndDate = nextWeek.toISOString().split('T')[0];
        
        renderCharts();
    }
}

// 渲染图表
function renderCharts() {
    // 确保tasks变量可用
    if (typeof tasks === 'undefined' || tasks.length === 0) return;

    // 获取图表数据（基于所有任务，而不是筛选后的任务）
    const priorityData = {
        high: tasks.filter(t => t.priority === 'high').length,
        medium: tasks.filter(t => t.priority === 'medium').length,
        low: tasks.filter(t => t.priority === 'low').length
    };

    const completionData = {
        completed: tasks.filter(t => t.completed).length,
        pending: tasks.filter(t => !t.completed).length
    };

    // 销毁已存在的图表实例（如果有的话）
    if (priorityChartInstance) {
        priorityChartInstance.destroy();
        priorityChartInstance = null;
    }
    if (completionChartInstance) {
        completionChartInstance.destroy();
        completionChartInstance = null;
    }
    if (daysChartInstance) {
        daysChartInstance.destroy();
        daysChartInstance = null;
    }

    // 创建优先级图表
    const priorityCtx = document.getElementById('priorityChart').getContext('2d');
    priorityChartInstance = new Chart(priorityCtx, {
        type: 'pie',
        data: {
            labels: ['高优先级', '中优先级', '低优先级'],
            datasets: [{
                data: [priorityData.high, priorityData.medium, priorityData.low],
                backgroundColor: [
                    '#e74c3c', // 红色 - 高优先级
                    '#f39c12', // 橙色 - 中优先级
                    '#27ae60'  // 绿色 - 低优先级
                ],
                borderWidth: 1
            }]
        },
        options: {
            responsive: true,
            plugins: {
                legend: {
                    position: 'bottom',
                },
                title: {
                    display: true,
                    text: '任务按优先级分布'
                },
                tooltip: {
                    callbacks: {
                        label: function(context) {
                            return `${context.label}: ${context.raw} 个任务`;
                        }
                    }
                },
                datalabels: {
                    color: '#fff',
                    formatter: (value, ctx) => {
                        let sum = 0;
                        const dataArr = ctx.chart.data.datasets[0].data;
                        dataArr.map(data => {
                            sum += data;
                        });
                        const percentage = (value * 100 / sum).toFixed(1) + '%';
                        return percentage;
                    },
                    font: {
                        weight: 'bold',
                        size: 14
                    }
                }
            },
            interaction: {
                intersect: false,
                mode: 'index'
            }
        }
    });

    // 创建完成状态图表
    const completionCtx = document.getElementById('completionChart').getContext('2d');
    completionChartInstance = new Chart(completionCtx, {
        type: 'doughnut',
        data: {
            labels: ['已完成', '待完成'],
            datasets: [{
                data: [completionData.completed, completionData.pending],
                backgroundColor: [
                    '#27ae60', // 绿色 - 已完成
                    '#3498db'  // 蓝色 - 待完成
                ],
                borderWidth: 1
            }]
        },
        options: {
            responsive: true,
            plugins: {
                legend: {
                    position: 'bottom',
                },
                title: {
                    display: true,
                    text: '任务按完成状态分布'
                },
                tooltip: {
                    callbacks: {
                        label: function(context) {
                            return `${context.label}: ${context.raw} 个任务`;
                        }
                    }
                },
                datalabels: {
                    color: '#fff',
                    formatter: (value, ctx) => {
                        let sum = 0;
                        const dataArr = ctx.chart.data.datasets[0].data;
                        dataArr.map(data => {
                            sum += data;
                        });
                        const percentage = (value * 100 / sum).toFixed(1) + '%';
                        return percentage;
                    },
                    font: {
                        weight: 'bold',
                        size: 14
                    }
                }
            },
            interaction: {
                intersect: false,
                mode: 'index'
            }
        }
    });

    // 创建以天为单位的任务分布图表
    const daysData = getTasksByDays(chartStartDate, chartEndDate);
    const daysCtx = document.getElementById('daysChart').getContext('2d');
    daysChartInstance = new Chart(daysCtx, {
        type: 'bar',
        data: {
            labels: daysData.labels,
            datasets: [{
                label: '任务数量',
                data: daysData.values,
                backgroundColor: '#3498db',
                borderColor: '#2980b9',
                borderWidth: 1
            }]
        },
        options: {
            responsive: true,
            plugins: {
                legend: {
                    display: false
                },
                title: {
                    display: true,
                    text: '任务按日期分布'
                },
                tooltip: {
                    callbacks: {
                        label: function(context) {
                            return `任务数量: ${context.raw} 个`;
                        }
                    }
                },
                datalabels: {
                    anchor: 'end',
                    align: 'top',
                    color: '#2c3e50',
                    font: {
                        weight: 'bold',
                        size: 12
                    },
                    formatter: Math.round
                }
            },
            scales: {
                y: {
                    beginAtZero: true,
                    ticks: {
                        precision: 0
                    }
                }
            },
            interaction: {
                intersect: false,
                mode: 'index'
            }
        }
    });
}

// 获取以天为单位的任务分布数据
function getTasksByDays(startDateStr, endDateStr) {
    // 确保tasks变量可用
    if (typeof tasks === 'undefined') {
        return { labels: [], values: [] };
    }
    
    const days = [];
    const values = [];
    
    // 如果没有提供日期范围，则默认显示未来7天
    if (!startDateStr || !endDateStr) {
        const today = new Date();
        startDateStr = today.toISOString().split('T')[0];
        const nextWeek = new Date();
        nextWeek.setDate(today.getDate() + 7);
        endDateStr = nextWeek.toISOString().split('T')[0];
    }
    
    // 解析日期
    const startDate = new Date(startDateStr);
    const endDate = new Date(endDateStr);
    
    // 生成日期范围内的所有日期
    const currentDate = new Date(startDate);
    while (currentDate <= endDate) {
        const month = currentDate.getMonth() + 1;
        const day = currentDate.getDate();
        days.push(`${month}-${day}`);
        
        // 统计这一天的任务数量
        const dateString = currentDate.toISOString().split('T')[0];
        const count = tasks.filter(task => task.date === dateString).length;
        values.push(count);
        
        // 移动到下一天
        currentDate.setDate(currentDate.getDate() + 1);
    }
    
    return {
        labels: days,
        values: values
    };
}

// 更新日期分布图表
function updateDaysChart() {
    chartStartDate = document.getElementById('start-date').value;
    chartEndDate = document.getElementById('end-date').value;
    
    if (!chartStartDate || !chartEndDate) {
        showAlert('请选择开始日期和结束日期');
        return;
    }
    
    if (new Date(chartStartDate) > new Date(chartEndDate)) {
        showAlert('开始日期不能晚于结束日期');
        return;
    }
    
    // 重新渲染图表
    if (daysChartInstance) {
        daysChartInstance.destroy();
        daysChartInstance = null;
    }
    
    const daysData = getTasksByDays(chartStartDate, chartEndDate);
    const daysCtx = document.getElementById('daysChart').getContext('2d');
    daysChartInstance = new Chart(daysCtx, {
        type: 'bar',
        data: {
            labels: daysData.labels,
            datasets: [{
                label: '任务数量',
                data: daysData.values,
                backgroundColor: '#3498db',
                borderColor: '#2980b9',
                borderWidth: 1
            }]
        },
        options: {
            responsive: true,
            plugins: {
                legend: {
                    display: false
                },
                title: {
                    display: true,
                    text: '任务按日期分布'
                }
            },
            scales: {
                y: {
                    beginAtZero: true,
                    ticks: {
                        precision: 0
                    }
                }
            }
        }
    });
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