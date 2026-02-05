document.addEventListener('DOMContentLoaded', () => {
    const taskList = document.getElementById('taskList');
    const addTaskForm = document.getElementById('addTaskForm');

    // Load tasks on startup
    fetchTasks();

    addTaskForm.addEventListener('submit', (e) => {
        e.preventDefault();
        const description = document.getElementById('description').value;
        const priority = document.getElementById('priority').value;

        fetch('/api/add', {
            method: 'POST',
            body: `description=${encodeURIComponent(description)}&priority=${encodeURIComponent(priority)}`
        })
        .then(res => res.json())
        .then(() => {
            document.getElementById('description').value = '';
            fetchTasks(); // Refresh list
        });
    });

    window.markComplete = (index) => {
        fetch('/api/complete', {
            method: 'POST',
            body: `index=${index}`
        }).then(() => fetchTasks());
    };

    window.deleteTask = (index) => {
        if(confirm('Are you sure?')) {
            fetch('/api/delete', {
                method: 'POST',
                body: `index=${index}`
            }).then(() => fetchTasks());
        }
    };

    function fetchTasks() {
        fetch('/api/tasks')
            .then(res => res.json())
            .then(tasks => {
                taskList.innerHTML = '';
                tasks.forEach((task, index) => {
                    const div = document.createElement('div');
                    div.className = `task-item priority-${task.priority} ${task.isComplete ? 'completed' : ''}`;
                    
                    div.innerHTML = `
                        <div class="task-info">
                            <span class="task-desc">${task.description}</span>
                            <span class="task-meta">${task.priority} Priority</span>
                        </div>
                        <div class="task-actions">
                            ${!task.isComplete ? `<button class="btn-complete" onclick="markComplete(${index})">Done</button>` : ''}
                            <button class="btn-delete" onclick="deleteTask(${index})">Delete</button>
                        </div>
                    `;
                    taskList.appendChild(div);
                });
            });
    }
});
