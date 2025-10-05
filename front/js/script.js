//import Big from "big.js";

const xRadio = document.querySelectorAll('input[name="x_input"]');
const rRadio = document.querySelectorAll('input[name="r_input"]');
const yText = document.querySelector('input[name="y_input"]');
const readyButton = document.querySelector('#ready-button');

function getSelectedValue(radioNodeList) {
    for (const radio of radioNodeList) {
        if (radio.checked) return parseFloat(radio.value);
    }
    return null;
}

readyButton.addEventListener('click', function() {
    const x = getSelectedValue(xRadio);
    const r = getSelectedValue(rRadio);
    const y = (yText.value);

    document.getElementById('server-errors').textContent = ""

    if (x !== null && r !== null && !isNaN(y)) {

        fetch('/api/coordinates', {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify({x, y, r})
        })
            .then(response => {

                if (response.ok) { // status 200-299
                    return response.json();
                } else {
                    throw new Error('Server error: ' + response.status);
                }

            })
            .then(data => {

                const result = data.result;
                const isValidate = data.isValidate;
                const serverDateTime = data.serverTime;
                const processingMs = data.processingMs;

                const serverTime = serverDateTime.match(/(\d{2}:\d{2}:\d{2})/)[0];

                if (!isValidate) {
                    document.getElementById('server-errors').textContent = "Проверьте корректность заполнение поля Изменение Y!";

                } else {

                    drawPoint(x, y, r, result)
                    addRow(x, y, r, result, serverTime, processingMs);
                }

            })
            .catch(error => {

                if (error.message === "Server error: 503") {
                    document.getElementById('server-errors').textContent = "Cервер временно недоступен";
                } else {
                    document.getElementById('server-errors').textContent = error.message;
                }

            });

    } else {

        document.getElementById('server-errors').textContent =  "Проверьте выбраны ли все координаты!";

    }

});

function addRow(x, y, r, result, serverTime, processingMs) {
    const tableBody = document.querySelector("#result-table tbody");

    const row = document.createElement("tr");

    row.innerHTML = `
        <td>${x}</td>
        <td>${y}</td>
        <td>${r}</td>
        <td>${result}</td>
        <td>${serverTime}</td>
        <td>${processingMs}</td>
    `;

    tableBody.appendChild(row);
}

