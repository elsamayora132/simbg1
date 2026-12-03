/*
   Licensed to the Apache Software Foundation (ASF) under one or more
   contributor license agreements.  See the NOTICE file distributed with
   this work for additional information regarding copyright ownership.
   The ASF licenses this file to You under the Apache License, Version 2.0
   (the "License"); you may not use this file except in compliance with
   the License.  You may obtain a copy of the License at

       http://www.apache.org/licenses/LICENSE-2.0

   Unless required by applicable law or agreed to in writing, software
   distributed under the License is distributed on an "AS IS" BASIS,
   WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
   See the License for the specific language governing permissions and
   limitations under the License.
*/
var showControllersOnly = false;
var seriesFilter = "";
var filtersOnlySampleSeries = true;

/*
 * Add header in statistics table to group metrics by category
 * format
 *
 */
function summaryTableHeader(header) {
    var newRow = header.insertRow(-1);
    newRow.className = "tablesorter-no-sort";
    var cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 1;
    cell.innerHTML = "Requests";
    newRow.appendChild(cell);

    cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 3;
    cell.innerHTML = "Executions";
    newRow.appendChild(cell);

    cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 7;
    cell.innerHTML = "Response Times (ms)";
    newRow.appendChild(cell);

    cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 1;
    cell.innerHTML = "Throughput";
    newRow.appendChild(cell);

    cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 2;
    cell.innerHTML = "Network (KB/sec)";
    newRow.appendChild(cell);
}

/*
 * Populates the table identified by id parameter with the specified data and
 * format
 *
 */
function createTable(table, info, formatter, defaultSorts, seriesIndex, headerCreator) {
    var tableRef = table[0];

    // Create header and populate it with data.titles array
    var header = tableRef.createTHead();

    // Call callback is available
    if(headerCreator) {
        headerCreator(header);
    }

    var newRow = header.insertRow(-1);
    for (var index = 0; index < info.titles.length; index++) {
        var cell = document.createElement('th');
        cell.innerHTML = info.titles[index];
        newRow.appendChild(cell);
    }

    var tBody;

    // Create overall body if defined
    if(info.overall){
        tBody = document.createElement('tbody');
        tBody.className = "tablesorter-no-sort";
        tableRef.appendChild(tBody);
        var newRow = tBody.insertRow(-1);
        var data = info.overall.data;
        for(var index=0;index < data.length; index++){
            var cell = newRow.insertCell(-1);
            cell.innerHTML = formatter ? formatter(index, data[index]): data[index];
        }
    }

    // Create regular body
    tBody = document.createElement('tbody');
    tableRef.appendChild(tBody);

    var regexp;
    if(seriesFilter) {
        regexp = new RegExp(seriesFilter, 'i');
    }
    // Populate body with data.items array
    for(var index=0; index < info.items.length; index++){
        var item = info.items[index];
        if((!regexp || filtersOnlySampleSeries && !info.supportsControllersDiscrimination || regexp.test(item.data[seriesIndex]))
                &&
                (!showControllersOnly || !info.supportsControllersDiscrimination || item.isController)){
            if(item.data.length > 0) {
                var newRow = tBody.insertRow(-1);
                for(var col=0; col < item.data.length; col++){
                    var cell = newRow.insertCell(-1);
                    cell.innerHTML = formatter ? formatter(col, item.data[col]) : item.data[col];
                }
            }
        }
    }

    // Add support of columns sort
    table.tablesorter({sortList : defaultSorts});
}

$(document).ready(function() {

    // Customize table sorter default options
    $.extend( $.tablesorter.defaults, {
        theme: 'blue',
        cssInfoBlock: "tablesorter-no-sort",
        widthFixed: true,
        widgets: ['zebra']
    });

    var data = {"OkPercent": 100.0, "KoPercent": 0.0};
    var dataset = [
        {
            "label" : "FAIL",
            "data" : data.KoPercent,
            "color" : "#FF6347"
        },
        {
            "label" : "PASS",
            "data" : data.OkPercent,
            "color" : "#9ACD32"
        }];
    $.plot($("#flot-requests-summary"), dataset, {
        series : {
            pie : {
                show : true,
                radius : 1,
                label : {
                    show : true,
                    radius : 3 / 4,
                    formatter : function(label, series) {
                        return '<div style="font-size:8pt;text-align:center;padding:2px;color:white;">'
                            + label
                            + '<br/>'
                            + Math.round10(series.percent, -2)
                            + '%</div>';
                    },
                    background : {
                        opacity : 0.5,
                        color : '#000'
                    }
                }
            }
        },
        legend : {
            show : true
        }
    });

    // Creates APDEX table
    createTable($("#apdexTable"), {"supportsControllersDiscrimination": true, "overall": {"data": [0.9532710280373832, 500, 1500, "Total"], "isController": false}, "titles": ["Apdex", "T (Toleration threshold)", "F (Frustration threshold)", "Label"], "items": [{"data": [1.0, 500, 1500, "GET /api/internal/menu-siklus/{id}/kebutuhan-bahan"], "isController": false}, {"data": [0.99375, 500, 1500, "GET /api/bahan-baku"], "isController": false}, {"data": [0.9875, 500, 1500, "GET /api/bahan-baku/{id}"], "isController": false}, {"data": [1.0, 500, 1500, "GET /api/kelompok/{id}"], "isController": false}, {"data": [1.0, 500, 1500, "GET /api/menu/statistik (bulanan)"], "isController": false}, {"data": [0.9924242424242424, 500, 1500, "GET /api/menu/statistik (kuartalan)"], "isController": false}, {"data": [0.9916666666666667, 500, 1500, "GET /api/internal/menu-siklus/{id}"], "isController": false}, {"data": [0.6012658227848101, 500, 1500, "GET /api/resep"], "isController": false}, {"data": [1.0, 500, 1500, "GET /api/internal/bahan-baku"], "isController": false}, {"data": [1.0, 500, 1500, "GET /api/kelompok"], "isController": false}, {"data": [0.9375, 500, 1500, "GET / (Beranda)"], "isController": false}, {"data": [0.9868421052631579, 500, 1500, "GET /api/resep/{id}"], "isController": false}]}, function(index, item){
        switch(index){
            case 0:
                item = item.toFixed(3);
                break;
            case 1:
            case 2:
                item = formatDuration(item);
                break;
        }
        return item;
    }, [[0, 0]], 3);

    // Create statistics table
    createTable($("#statisticsTable"), {"supportsControllersDiscrimination": true, "overall": {"data": ["Total", 856, 0, 0.0, 285.6705607476632, 242, 869, 252.0, 497.60000000000014, 512.0, 575.8599999999999, 14.478291020415066, 64.75377602625036, 5.76292948070125], "isController": false}, "titles": ["Label", "#Samples", "FAIL", "Error %", "Average", "Min", "Max", "Median", "90th pct", "95th pct", "99th pct", "Transactions/s", "Received", "Sent"], "items": [{"data": ["GET /api/internal/menu-siklus/{id}/kebutuhan-bahan", 60, 0, 0.0, 251.0, 242, 264, 249.5, 259.9, 261.95, 264.0, 1.4875418371141689, 1.2854501750960703, 0.694379880996653], "isController": false}, {"data": ["GET /api/bahan-baku", 80, 0, 0.0, 257.8249999999999, 243, 569, 250.5, 263.8, 277.75, 569.0, 1.4349518394288892, 14.937845145154348, 0.5423109002529103], "isController": false}, {"data": ["GET /api/bahan-baku/{id}", 80, 0, 0.0, 258.68750000000006, 242, 580, 249.0, 261.9, 268.85, 580.0, 1.4352092714518936, 1.1576280251520426, 0.5536207638901347], "isController": false}, {"data": ["GET /api/kelompok/{id}", 71, 0, 0.0, 251.07042253521124, 242, 266, 251.0, 261.0, 264.0, 266.0, 1.3970877607241243, 0.9589797631345927, 0.5334583148858717], "isController": false}, {"data": ["GET /api/menu/statistik (bulanan)", 68, 0, 0.0, 255.8970588235294, 246, 282, 255.0, 267.0, 268.55, 282.0, 1.3709401020140723, 2.191551077599242, 0.5569444164432169], "isController": false}, {"data": ["GET /api/menu/statistik (kuartalan)", 66, 0, 0.0, 261.12121212121207, 245, 618, 254.5, 266.3, 270.65, 618.0, 1.3663181865231342, 1.1994099989649105, 0.5577353534830762], "isController": false}, {"data": ["GET /api/internal/menu-siklus/{id}", 60, 0, 0.0, 257.00000000000006, 242, 595, 250.5, 261.8, 263.95, 595.0, 1.4876524843796488, 0.8526156727288505, 0.6711869607259744], "isController": false}, {"data": ["GET /api/resep", 79, 0, 0.0, 519.4683544303797, 492, 869, 509.0, 534.0, 549.0, 869.0, 1.4360503162946268, 32.04176617147168, 0.535714082836472], "isController": false}, {"data": ["GET /api/internal/bahan-baku", 63, 0, 0.0, 252.15873015873018, 243, 278, 250.0, 263.6, 268.6, 278.0, 1.3501350135013501, 12.662768788039518, 0.5972765245274527], "isController": false}, {"data": ["GET /api/kelompok", 73, 0, 0.0, 250.53424657534254, 242, 273, 248.0, 260.0, 263.3, 273.0, 1.4057114247751825, 2.131753703231211, 0.5285145493539505], "isController": false}, {"data": ["GET / (Beranda)", 80, 0, 0.0, 315.1875000000001, 243, 575, 253.0, 501.9, 520.85, 575.0, 1.426762497547752, 0.8623797005136346, 0.5197093863137807], "isController": false}, {"data": ["GET /api/resep/{id}", 76, 0, 0.0, 261.10526315789474, 243, 580, 251.0, 264.3, 271.0499999999998, 580.0, 1.4230077890952666, 2.1885802747247602, 0.541965857174955], "isController": false}]}, function(index, item){
        switch(index){
            // Errors pct
            case 3:
                item = item.toFixed(2) + '%';
                break;
            // Mean
            case 4:
            // Mean
            case 7:
            // Median
            case 8:
            // Percentile 1
            case 9:
            // Percentile 2
            case 10:
            // Percentile 3
            case 11:
            // Throughput
            case 12:
            // Kbytes/s
            case 13:
            // Sent Kbytes/s
                item = item.toFixed(2);
                break;
        }
        return item;
    }, [[0, 0]], 0, summaryTableHeader);

    // Create error table
    createTable($("#errorsTable"), {"supportsControllersDiscrimination": false, "titles": ["Type of error", "Number of errors", "% in errors", "% in all samples"], "items": []}, function(index, item){
        switch(index){
            case 2:
            case 3:
                item = item.toFixed(2) + '%';
                break;
        }
        return item;
    }, [[1, 1]]);

        // Create top5 errors by sampler
    createTable($("#top5ErrorsBySamplerTable"), {"supportsControllersDiscrimination": false, "overall": {"data": ["Total", 856, 0, "", "", "", "", "", "", "", "", "", ""], "isController": false}, "titles": ["Sample", "#Samples", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors"], "items": [{"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}]}, function(index, item){
        return item;
    }, [[0, 0]], 0);

});
