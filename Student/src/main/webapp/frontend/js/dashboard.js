// dashboard.js - StudentAI main frontend logic

let allTodos = [];

// ===== PAGE NAVIGATION =====
document.querySelectorAll('.nav-item').forEach(item => {
    item.addEventListener('click', function (e) {
        e.preventDefault();
        const page = this.dataset.page;
        switchPage(page, this);
    });
});

function switchPage(pageName, navEl) {
    // hide all pages
    document.querySelectorAll('.page').forEach(p => p.classList.remove('active'));
    document.querySelectorAll('.nav-item').forEach(n => n.classList.remove('active'));

    // show target page
    document.getElementById('page-' + pageName).classList.add('active');
    if (navEl) navEl.classList.add('active');

    // update heading
    const headings = {
        overview: ['Overview', "Welcome back! Let's study smart today."],
        doubt:    ['AI Doubt Solver', 'Ask any academic question — powered by Gemini AI'],
        predict:  ['Performance Tracker', 'Track study sessions & predict your score with ML'],
        notes:    ['My Notes', 'All your important notes in one place'],
        todos:    ['Task Manager', 'Stay organized and on top of your tasks']
    };

    if (headings[pageName]) {
        document.getElementById('pageHeading').textContent = headings[pageName][0];
        document.getElementById('pageSub').textContent     = headings[pageName][1];
    }

    // load data for that page
    if (pageName === 'notes')  loadNotes();
    if (pageName === 'todos')  loadTodos();
    if (pageName === 'overview') loadOverviewStats();
}

// ===== LOAD OVERVIEW STATS =====
async function loadOverviewStats() {
    try {
        const [notesRes, todosRes] = await Promise.all([
            fetch('../../backend/notes'),
            fetch('../../backend/todos')
        ]);

        const notes = await notesRes.json();
        const todos = await todosRes.json();

        document.getElementById('totalNotes').textContent    = notes.length;
        document.getElementById('pendingTasks').textContent  = todos.filter(t => !t.isDone).length;
        document.getElementById('completedTasks').textContent = todos.filter(t => t.isDone).length;
    } catch (err) {
        console.log('Stats load error:', err);
    }
}

// ===== QUICK ASK (OVERVIEW) =====
async function quickAsk() {
    const q = document.getElementById('quickQuestion').value.trim();
    if (!q) return;

    const ansBox = document.getElementById('quickAnswer');
    ansBox.classList.remove('hidden');
    ansBox.textContent = '⏳ Thinking...';

    try {
        const fd = new FormData();
        fd.append('question', q);

        const res  = await fetch('../../backend/doubt', { method: 'POST', body: fd });
        const data = await res.json();

        if (data.answer) {
            ansBox.textContent = data.answer;
        } else {
            ansBox.textContent = '❌ ' + (data.error || 'Error aaya, try again');
        }
    } catch (err) {
        ansBox.textContent = '❌ Network error. Check connection.';
    }
}

// Enter key for quick ask
document.getElementById('quickQuestion').addEventListener('keydown', function (e) {
    if (e.key === 'Enter') quickAsk();
});

// ===== QUICK ADD TASK (OVERVIEW) =====
async function quickAddTask() {
    const task    = document.getElementById('quickTask').value.trim();
    const subject = document.getElementById('quickSubject').value.trim();
    const msgEl   = document.getElementById('quickTodoMsg');

    if (!task) {
        showMsg(msgEl, 'Task likhо pehle!', 'error');
        return;
    }

    const fd = new FormData();
    fd.append('task', task);
    fd.append('subject', subject);
    fd.append('dueDate', '');

    try {
        const res  = await fetch('../../backend/todos', { method: 'POST', body: fd });
        const data = await res.json();

        if (data.success) {
            showMsg(msgEl, '✅ Task added!', 'success');
            document.getElementById('quickTask').value    = '';
            document.getElementById('quickSubject').value = '';
            loadOverviewStats();
        } else {
            showMsg(msgEl, '❌ Failed to add task', 'error');
        }
    } catch (err) {
        showMsg(msgEl, '❌ Error: ' + err.message, 'error');
    }
}

// ===== DOUBT SOLVER =====
async function askDoubt() {
    const question = document.getElementById('doubtQuestion').value.trim();
    const subject  = document.getElementById('doubtSubject').value;
    const chatBox  = document.getElementById('chatBox');
    const askBtn   = document.getElementById('askBtn');

    if (!question) return;

    // clear welcome message
    const welcome = chatBox.querySelector('.chat-welcome');
    if (welcome) welcome.remove();

    // add user message
    appendChatMsg('user', question, subject);
    document.getElementById('doubtQuestion').value = '';

    // show typing indicator
    const typingEl = document.createElement('div');
    typingEl.className = 'typing-indicator';
    typingEl.innerHTML = '<div class="typing-dot"></div><div class="typing-dot"></div><div class="typing-dot"></div>';
    chatBox.appendChild(typingEl);
    chatBox.scrollTop = chatBox.scrollHeight;

    askBtn.disabled = true;

    const fd = new FormData();
    fd.append('question', question);
    fd.append('subject', subject);

    try {
        const res  = await fetch('../../backend/doubt', { method: 'POST', body: fd });
        const data = await res.json();

        typingEl.remove();

        if (data.answer) {
            appendChatMsg('ai', data.answer, '');
        } else {
            appendChatMsg('ai', '❌ ' + (data.error || 'Kuch toh gadbad hai, try again'), '');
        }
    } catch (err) {
        typingEl.remove();
        appendChatMsg('ai', '❌ Network error. Internet check karo.', '');
    }

    askBtn.disabled = false;
    chatBox.scrollTop = chatBox.scrollHeight;
}

function appendChatMsg(role, text, subject) {
    const chatBox = document.getElementById('chatBox');
    const msgEl   = document.createElement('div');
    msgEl.className = 'chat-message ' + role;

    const label   = role === 'user' ? '👤 You' + (subject ? ' · ' + subject : '') : '🤖 AI Assistant';
    const bubble  = document.createElement('div');
    bubble.className = 'msg-bubble';
    bubble.textContent = text;

    const labelEl  = document.createElement('div');
    labelEl.className = 'msg-label';
    labelEl.textContent = label;

    msgEl.appendChild(labelEl);
    msgEl.appendChild(bubble);
    chatBox.appendChild(msgEl);
    chatBox.scrollTop = chatBox.scrollHeight;
}

// Enter to send (Shift+Enter = newline)
document.getElementById('doubtQuestion').addEventListener('keydown', function (e) {
    if (e.key === 'Enter' && !e.shiftKey) {
        e.preventDefault();
        askDoubt();
    }
});

// ===== PERFORMANCE - ADD SESSION =====
async function addSession() {
    const subject = document.getElementById('sessSubject').value;
    const hours   = document.getElementById('sessHours').value;
    const score   = document.getElementById('sessScore').value;
    const date    = document.getElementById('sessDate').value;
    const msgEl   = document.getElementById('sessionMsg');

    if (!hours || !score || !date) {
        showMsg(msgEl, '⚠️ Sab fields fill karo', 'error');
        return;
    }

    try {
        const url = `../../backend/predict?subject=${encodeURIComponent(subject)}&hours=${hours}&score=${score}&date=${date}`;
        const res  = await fetch(url);
        const data = await res.json();

        if (data.success) {
            showMsg(msgEl, '✅ Session saved!', 'success');
            document.getElementById('sessHours').value = '';
            document.getElementById('sessScore').value = '';
            document.getElementById('sessDate').value  = '';
        } else {
            showMsg(msgEl, '❌ Save failed: ' + (data.error || ''), 'error');
        }
    } catch (err) {
        showMsg(msgEl, '❌ Error: ' + err.message, 'error');
    }
}

// ===== ML PREDICT SCORE =====
async function predictScore() {
    const hours   = document.getElementById('predictHours').value;
    const resultEl = document.getElementById('predictResult');

    if (!hours) return;

    const fd = new FormData();
    fd.append('hours', hours);

    try {
        const res  = await fetch('../../backend/predict', { method: 'POST', body: fd });
        const data = await res.json();

        if (data.predictedScore !== undefined) {
            document.getElementById('predictedScore').textContent = data.predictedScore;
            document.getElementById('r2Val').textContent          = (data.r2 * 100).toFixed(1) + '%';
            document.getElementById('dataPoints').textContent     = data.datapointsUsed;
            document.getElementById('predictSuggestion').textContent = '💡 ' + data.suggestion;
            resultEl.classList.remove('hidden');
        } else {
            alert('Prediction failed: ' + (data.error || 'unknown error'));
        }
    } catch (err) {
        alert('Error: ' + err.message);
    }
}

// ===== NOTES =====
async function loadNotes() {
    const grid = document.getElementById('notesGrid');
    grid.innerHTML = '<div class="empty-state">Loading...</div>';

    try {
        const res   = await fetch('../../backend/notes');
        const notes = await res.json();

        if (notes.length === 0) {
            grid.innerHTML = '<div class="empty-state">📝 Abhi koi notes nahi hain. Pehla note add karo!</div>';
            return;
        }

        grid.innerHTML = '';
        notes.forEach(n => {
            const card = document.createElement('div');
            card.className = 'note-card';
            const dateStr = n.createdAt ? n.createdAt.split(' ')[0] : '';
            card.innerHTML = `
                <div class="note-card-subject">${n.subject || 'General'}</div>
                <div class="note-card-title">${escapeHtml(n.title)}</div>
                <div class="note-card-content">${escapeHtml(n.content || '')}</div>
                <div class="note-card-footer">
                    <span class="note-date">${dateStr}</span>
                    <button class="btn-delete" onclick="deleteNote(${n.id})">Delete</button>
                </div>
            `;
            grid.appendChild(card);
        });

        // update stats
        document.getElementById('totalNotes').textContent = notes.length;
    } catch (err) {
        grid.innerHTML = '<div class="empty-state">❌ Load failed</div>';
    }
}

async function addNote() {
    const title   = document.getElementById('noteTitle').value.trim();
    const content = document.getElementById('noteContent').value.trim();
    const subject = document.getElementById('noteSubject').value;
    const msgEl   = document.getElementById('noteMsg');

    if (!title) {
        showMsg(msgEl, '⚠️ Title likhna zaroori hai', 'error');
        return;
    }

    const fd = new FormData();
    fd.append('title', title);
    fd.append('content', content);
    fd.append('subject', subject);

    try {
        const res  = await fetch('../../backend/notes', { method: 'POST', body: fd });
        const data = await res.json();

        if (data.success) {
            showMsg(msgEl, '✅ Note saved!', 'success');
            document.getElementById('noteTitle').value   = '';
            document.getElementById('noteContent').value = '';
            loadNotes();
        } else {
            showMsg(msgEl, '❌ Save failed', 'error');
        }
    } catch (err) {
        showMsg(msgEl, '❌ Error: ' + err.message, 'error');
    }
}

async function deleteNote(noteId) {
    if (!confirm('Note delete karein?')) return;

    const fd = new FormData();
    fd.append('action', 'delete');
    fd.append('noteId', noteId);

    try {
        const res  = await fetch('../../backend/notes', { method: 'POST', body: fd });
        const data = await res.json();
        if (data.success) loadNotes();
    } catch (err) {
        alert('Delete failed');
    }
}

// ===== TODOS =====
async function loadTodos() {
    try {
        const res  = await fetch('../../backend/todos');
        allTodos   = await res.json();
        renderTodos('all');
        document.getElementById('pendingTasks').textContent   = allTodos.filter(t => !t.isDone).length;
        document.getElementById('completedTasks').textContent = allTodos.filter(t => t.isDone).length;
    } catch (err) {
        document.getElementById('todosList').innerHTML = '<div class="empty-state">❌ Load failed</div>';
    }
}

function filterTodos(filter, tabEl) {
    document.querySelectorAll('.tab').forEach(t => t.classList.remove('active'));
    if (tabEl) tabEl.classList.add('active');
    renderTodos(filter);
}

function renderTodos(filter) {
    const list   = document.getElementById('todosList');
    let filtered = allTodos;

    if (filter === 'pending') filtered = allTodos.filter(t => !t.isDone);
    if (filter === 'done')    filtered = allTodos.filter(t => t.isDone);

    if (filtered.length === 0) {
        list.innerHTML = '<div class="empty-state">📋 Yahan kuch nahi hai abhi.</div>';
        return;
    }

    list.innerHTML = '';
    filtered.forEach(t => {
        const item = document.createElement('div');
        item.className = 'todo-item' + (t.isDone ? ' done' : '');

        const checkClass = t.isDone ? 'todo-check checked' : 'todo-check';
        const checkIcon  = t.isDone ? '✓' : '';
        const dueText    = t.dueDate ? ' · Due: ' + t.dueDate : '';

        item.innerHTML = `
            <div class="${checkClass}" onclick="${t.isDone ? '' : 'markDone(' + t.id + ')'}">${checkIcon}</div>
            <div class="todo-info">
                <div class="todo-task">${escapeHtml(t.task)}</div>
                <div class="todo-meta">${t.subject || 'General'}${dueText}</div>
            </div>
            <button class="btn-delete" onclick="deleteTodo(${t.id})">✕</button>
        `;
        list.appendChild(item);
    });
}

async function addTodo() {
    const task    = document.getElementById('todoTask').value.trim();
    const subject = document.getElementById('todoSubject').value;
    const due     = document.getElementById('todoDue').value;
    const msgEl   = document.getElementById('todoMsg');

    if (!task) {
        showMsg(msgEl, '⚠️ Task description likhо', 'error');
        return;
    }

    const fd = new FormData();
    fd.append('task', task);
    fd.append('subject', subject);
    fd.append('dueDate', due);

    try {
        const res  = await fetch('../../backend/todos', { method: 'POST', body: fd });
        const data = await res.json();

        if (data.success) {
            showMsg(msgEl, '✅ Task added!', 'success');
            document.getElementById('todoTask').value = '';
            loadTodos();
        } else {
            showMsg(msgEl, '❌ Failed', 'error');
        }
    } catch (err) {
        showMsg(msgEl, '❌ Error: ' + err.message, 'error');
    }
}

async function markDone(todoId) {
    const fd = new FormData();
    fd.append('action', 'done');
    fd.append('todoId', todoId);

    try {
        const res  = await fetch('../../backend/todos', { method: 'POST', body: fd });
        const data = await res.json();
        if (data.success) loadTodos();
    } catch (err) {
        alert('Error: ' + err.message);
    }
}

async function deleteTodo(todoId) {
    const fd = new FormData();
    fd.append('action', 'delete');
    fd.append('todoId', todoId);

    try {
        const res  = await fetch('../../backend/todos', { method: 'POST', body: fd });
        const data = await res.json();
        if (data.success) loadTodos();
    } catch (err) {
        alert('Delete failed');
    }
}

// ===== HELPERS =====
function showMsg(el, text, type) {
    el.textContent = text;
    el.className   = 'quick-msg ' + type;
    el.classList.remove('hidden');
    setTimeout(() => el.classList.add('hidden'), 3000);
}

function escapeHtml(str) {
    if (!str) return '';
    return str.replace(/&/g, '&amp;')
              .replace(/</g, '&lt;')
              .replace(/>/g, '&gt;')
              .replace(/"/g, '&quot;');
}

// ===== INIT =====
document.addEventListener('DOMContentLoaded', function () {
    loadOverviewStats();
    // set today's date as default in session form
    const today = new Date().toISOString().split('T')[0];
    const sessDate = document.getElementById('sessDate');
    if (sessDate) sessDate.value = today;
});
