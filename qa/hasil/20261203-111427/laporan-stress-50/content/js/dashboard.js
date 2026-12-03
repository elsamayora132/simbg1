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
    createTable($("#apdexTable"), {"supportsControllersDiscrimination": true, "overall": {"data": [0.9501411100658513, 500, 1500, "Total"], "isController": false}, "titles": ["Apdex", "T (Toleration threshold)", "F (Frustration threshold)", "Label"], "items": [{"data": [0.9933333333333333, 500, 1500, "GET /api/internal/menu-siklus/{id}/kebutuhan-bahan"], "isController": false}, {"data": [0.995, 500, 1500, "GET /api/bahan-baku"], "isController": false}, {"data": [0.995, 500, 1500, "GET /api/bahan-baku/{id}"], "isController": false}, {"data": [1.0, 500, 1500, "GET /api/kelompok/{id}"], "isController": false}, {"data": [1.0, 500, 1500, "GET /api/menu/statistik (bulanan)"], "isController": false}, {"data": [1.0, 500, 1500, "GET /api/menu/statistik (kuartalan)"], "isController": false}, {"data": [0.99, 500, 1500, "GET /api/internal/menu-siklus/{id}"], "isController": false}, {"data": [0.5820512820512821, 500, 1500, "GET /api/resep"], "isController": false}, {"data": [1.0, 500, 1500, "GET /api/internal/bahan-baku"], "isController": false}, {"data": [0.988950276243094, 500, 1500, "GET /api/kelompok"], "isController": false}, {"data": [0.915, 500, 1500, "GET / (Beranda)"], "isController": false}, {"data": [0.9946808510638298, 500, 1500, "GET /api/resep/{id}"], "isController": false}]}, function(index, item){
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
    createTable($("#statisticsTable"), {"supportsControllersDiscrimination": true, "overall": {"data": ["Total", 2126, 0, 0.0, 287.175917215428, 240, 1503, 254.0, 500.0, 516.0, 567.73, 35.787028464659045, 159.59747220445402, 14.244724159189996], "isController": false}, "titles": ["Label", "#Samples", "FAIL", "Error %", "Average", "Min", "Max", "Median", "90th pct", "95th pct", "99th pct", "Transactions/s", "Received", "Sent"], "items": [{"data": ["GET /api/internal/menu-siklus/{id}/kebutuhan-bahan", 150, 0, 0.0, 256.4466666666667, 242, 577, 253.0, 260.0, 262.45, 574.45, 3.708098487095817, 3.204415109265302, 1.7309287859685554], "isController": false}, {"data": ["GET /api/bahan-baku", 200, 0, 0.0, 258.03499999999985, 242, 873, 253.0, 261.0, 264.0, 599.730000000003, 3.584422101546678, 37.31404410183343, 1.3546595247056294], "isController": false}, {"data": ["GET /api/bahan-baku/{id}", 200, 0, 0.0, 257.60500000000025, 241, 840, 252.0, 259.9, 262.95, 830.3200000000052, 3.585000358500036, 2.8915268516526855, 1.3828858804760882], "isController": false}, {"data": ["GET /api/kelompok/{id}", 176, 0, 0.0, 251.67045454545462, 241, 262, 252.5, 258.0, 261.0, 262.0, 3.4644305342309356, 2.378047523965592, 1.3228440809416953], "isController": false}, {"data": ["GET /api/menu/statistik (bulanan)", 169, 0, 0.0, 257.1360946745563, 246, 279, 258.0, 264.0, 266.5, 274.1000000000001, 3.392756765438047, 5.423340980837951, 1.3783074359592067], "isController": false}, {"data": ["GET /api/menu/statistik (kuartalan)", 162, 0, 0.0, 256.64197530864215, 245, 291, 257.0, 264.0, 266.7, 278.4000000000001, 3.3360790774299836, 2.928500984606672, 1.3617979046540363], "isController": false}, {"data": ["GET /api/internal/menu-siklus/{id}", 150, 0, 0.0, 258.56666666666666, 241, 590, 252.0, 260.0, 263.45, 589.49, 3.7075485688862524, 2.1248646358569383, 1.6727416394779773], "isController": false}, {"data": ["GET /api/resep", 195, 0, 0.0, 520.8102564102563, 489, 1071, 514.0, 529.0, 534.2, 1050.84, 3.523480837684983, 78.61717211300434, 1.3144235156207649], "isController": false}, {"data": ["GET /api/internal/bahan-baku", 155, 0, 0.0, 252.51612903225805, 242, 267, 253.0, 260.0, 262.2, 266.44, 3.2812566154367246, 30.774102020618994, 1.4515715300711292], "isController": false}, {"data": ["GET /api/kelompok", 181, 0, 0.0, 259.6906077348066, 240, 708, 252.0, 259.8, 263.0, 616.9800000000007, 3.4770247425849083, 5.272792161326264, 1.3072798104445214], "isController": false}, {"data": ["GET / (Beranda)", 200, 0, 0.0, 323.69499999999977, 242, 1503, 255.0, 506.9, 515.95, 596.9200000000001, 3.565761557524648, 2.15512678510938, 1.2988565048405214], "isController": false}, {"data": ["GET /api/resep/{id}", 188, 0, 0.0, 257.3882978723405, 242, 750, 254.0, 261.0, 263.0, 602.2599999999975, 3.5249559380507742, 5.4214654348070646, 1.3425125154685567], "isController": false}]}, function(index, item){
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
    createTable($("#top5ErrorsBySamplerTable"), {"supportsControllersDiscrimination": false, "overall": {"data": ["Total", 2126, 0, "", "", "", "", "", "", "", "", "", ""], "isController": false}, "titles": ["Sample", "#Samples", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors"], "items": [{"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}]}, function(index, item){
        return item;
    }, [[0, 0]], 0);

});
