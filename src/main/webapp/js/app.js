function showModal(id) {
  document.getElementById(id).style.display = 'block';
}

function hideModal(id) {
  document.getElementById(id).style.display = 'none';
}

window.onclick = function(event) {
  if (event.target.classList.contains('modal')) {
    event.target.style.display = 'none';
  }
};

function addStep() {
  const container = document.getElementById('stepContainer');
  const row = document.createElement('div');
  row.className = 'step-row';
  row.innerHTML = `
    <input type="text" name="stepDesc" placeholder="Step description" class="step-desc">
    <input type="text" name="stepExpected" placeholder="Expected result" class="step-expected">
    <button type="button" class="btn btn-sm" onclick="removeStep(this)">X</button>
  `;
  container.appendChild(row);
}

function removeStep(btn) {
  const row = btn.closest('.step-row');
  if (document.querySelectorAll('.step-row').length > 1) {
    row.remove();
  }
}
