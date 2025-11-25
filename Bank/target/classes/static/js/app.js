
async function doTx(e) {
    e.preventDefault();
    const body = {
        cardNumber: document.getElementById('cardNumber').value,
        pin: document.getElementById('pin').value,
        amount: parseInt(document.getElementById('amount').value, 10),
        type: document.getElementById('type').value
    };
    const res = await fetch('/api/transactions', {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify(body)
    });
    const data = await res.json();
    document.getElementById('txResult').textContent = JSON.stringify(data, null, 2);
}

async function loadMyTx() {
    const res = await fetch('/api/customer/transactions');
    const data = await res.json();
    document.getElementById('myTx').textContent = JSON.stringify(data, null, 2);
}

async function loadAllTx() {
    const res = await fetch('/api/admin/transactions');
    const data = await res.json();
    document.getElementById('allTx').textContent = JSON.stringify(data, null, 2);
}

document.getElementById('txForm').addEventListener('submit', doTx);
