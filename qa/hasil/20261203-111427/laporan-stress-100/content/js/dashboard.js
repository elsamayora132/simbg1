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
    createTable($("#apdexTable"), {"supportsControllersDiscrimination": true, "overall": {"data": [0.9503646200893907, 500, 1500, "Total"], "isController": false}, "titles": ["Apdex", "T (Toleration threshold)", "F (Frustration threshold)", "Label"], "items": [{"data": [0.995, 500, 1500, "GET /api/internal/menu-siklus/{id}/kebutuhan-bahan"], "isController": false}, {"data": [0.99625, 500, 1500, "GET /api/bahan-baku"], "isController": false}, {"data": [0.99625, 500, 1500, "GET /api/bahan-baku/{id}"], "isController": false}, {"data": [0.995702005730659, 500, 1500, "GET /api/kelompok/{id}"], "isController": false}, {"data": [1.0, 500, 1500, "GET /api/menu/statistik (bulanan)"], "isController": false}, {"data": [0.9938080495356038, 500, 1500, "GET /api/menu/statistik (kuartalan)"], "isController": false}, {"data": [1.0, 500, 1500, "GET /api/internal/menu-siklus/{id}"], "isController": false}, {"data": [0.5895140664961637, 500, 1500, "GET /api/resep"], "isController": false}, {"data": [0.9968152866242038, 500, 1500, "GET /api/internal/bahan-baku"], "isController": false}, {"data": [0.9917127071823204, 500, 1500, "GET /api/kelompok"], "isController": false}, {"data": [0.90875, 500, 1500, "GET / (Beranda)"], "isController": false}, {"data": [0.9946380697050938, 500, 1500, "GET /api/resep/{id}"], "isController": false}]}, function(index, item){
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
    createTable($("#statisticsTable"), {"supportsControllersDiscrimination": true, "overall": {"data": ["Total", 4251, 0, 0.0, 289.3561514937666, 240, 1181, 255.0, 500.0, 521.0, 581.4399999999987, 71.52953054013125, 319.9432860876241, 28.477453122370857], "isController": false}, "titles": ["Label", "#Samples", "FAIL", "Error %", "Average", "Min", "Max", "Median", "90th pct", "95th pct", "99th pct", "Transactions/s", "Received", "Sent"], "items": [{"data": ["GET /api/internal/menu-siklus/{id}/kebutuhan-bahan", 300, 0, 0.0, 256.03999999999996, 241, 595, 253.0, 261.0, 263.0, 591.3500000000024, 7.3143971717664265, 6.320548694075338, 3.414337742289406], "isController": false}, {"data": ["GET /api/bahan-baku", 400, 0, 0.0, 259.22, 242, 746, 254.0, 265.0, 277.95, 409.7600000000002, 7.10126402499645, 73.92433187091677, 2.6837784938219], "isController": false}, {"data": ["GET /api/bahan-baku/{id}", 400, 0, 0.0, 256.7625000000002, 241, 602, 253.0, 262.0, 269.95, 411.2300000000007, 7.100003550001775, 5.726319269409634, 2.7387709006354504], "isController": false}, {"data": ["GET /api/kelompok/{id}", 349, 0, 0.0, 258.44126074498547, 240, 695, 252.0, 262.0, 265.0, 524.5, 6.8218690748450905, 4.682552190230458, 2.604834773695733], "isController": false}, {"data": ["GET /api/menu/statistik (bulanan)", 337, 0, 0.0, 261.207715133531, 243, 427, 258.0, 271.2, 281.09999999999997, 400.34000000000003, 6.763401368735826, 10.811607380285789, 2.7476318060489295], "isController": false}, {"data": ["GET /api/menu/statistik (kuartalan)", 323, 0, 0.0, 261.9349845201237, 244, 633, 257.0, 267.0, 271.8, 578.04, 6.651565074135091, 5.839083575731054, 2.7151896494028005], "isController": false}, {"data": ["GET /api/internal/menu-siklus/{id}", 302, 0, 0.0, 252.67880794701995, 241, 326, 252.0, 261.0, 264.0, 285.96999999999997, 6.5468577250753315, 3.752215255045633, 2.953758075180472], "isController": false}, {"data": ["GET /api/resep", 391, 0, 0.0, 525.9488491048604, 309, 1181, 518.0, 542.0, 568.4, 857.0399999999997, 7.055596658065214, 157.4270840852085, 2.632068284551672], "isController": false}, {"data": ["GET /api/internal/bahan-baku", 314, 0, 0.0, 254.61783439490446, 241, 636, 253.0, 260.0, 263.0, 266.70000000000005, 6.629647615227076, 62.178121799981, 2.932842157908072], "isController": false}, {"data": ["GET /api/kelompok", 362, 0, 0.0, 262.82872928176783, 241, 816, 253.0, 265.0, 310.6499999999997, 584.85, 6.90470740825513, 10.471168495365072, 2.5960081564240483], "isController": false}, {"data": ["GET / (Beranda)", 400, 0, 0.0, 324.24750000000023, 240, 1131, 257.0, 515.0, 525.95, 588.96, 7.06976086533873, 4.272752202672369, 2.5752156277063927], "isController": false}, {"data": ["GET /api/resep/{id}", 373, 0, 0.0, 260.78284182305606, 242, 717, 253.0, 264.6, 281.20000000000005, 595.26, 6.960123901401355, 10.704539795627998, 2.6508284390102816], "isController": false}]}, function(index, item){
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
    createTable($("#top5ErrorsBySamplerTable"), {"supportsControllersDiscrimination": false, "overall": {"data": ["Total", 4251, 0, "", "", "", "", "", "", "", "", "", ""], "isController": false}, "titles": ["Sample", "#Samples", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors"], "items": [{"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}]}, function(index, item){
        return item;
    }, [[0, 0]], 0);

});
