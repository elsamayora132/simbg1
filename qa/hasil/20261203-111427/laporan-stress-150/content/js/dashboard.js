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
    createTable($("#apdexTable"), {"supportsControllersDiscrimination": true, "overall": {"data": [0.9470542026708563, 500, 1500, "Total"], "isController": false}, "titles": ["Apdex", "T (Toleration threshold)", "F (Frustration threshold)", "Label"], "items": [{"data": [0.9955555555555555, 500, 1500, "GET /api/internal/menu-siklus/{id}/kebutuhan-bahan"], "isController": false}, {"data": [0.9908333333333333, 500, 1500, "GET /api/bahan-baku"], "isController": false}, {"data": [0.993322203672788, 500, 1500, "GET /api/bahan-baku/{id}"], "isController": false}, {"data": [0.989423076923077, 500, 1500, "GET /api/kelompok/{id}"], "isController": false}, {"data": [0.9930966469428008, 500, 1500, "GET /api/menu/statistik (bulanan)"], "isController": false}, {"data": [0.9887525562372188, 500, 1500, "GET /api/menu/statistik (kuartalan)"], "isController": false}, {"data": [0.9844789356984479, 500, 1500, "GET /api/internal/menu-siklus/{id}"], "isController": false}, {"data": [0.5781786941580757, 500, 1500, "GET /api/resep"], "isController": false}, {"data": [0.9945770065075922, 500, 1500, "GET /api/internal/bahan-baku"], "isController": false}, {"data": [0.9935661764705882, 500, 1500, "GET /api/kelompok"], "isController": false}, {"data": [0.92, 500, 1500, "GET / (Beranda)"], "isController": false}, {"data": [0.9919928825622776, 500, 1500, "GET /api/resep/{id}"], "isController": false}]}, function(index, item){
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
    createTable($("#statisticsTable"), {"supportsControllersDiscrimination": true, "overall": {"data": ["Total", 6365, 0, 0.0, 291.1123330714834, 240, 1506, 254.0, 503.0, 523.0, 614.0, 106.99996637864372, 476.3204525014289, 42.59270957662307], "isController": false}, "titles": ["Label", "#Samples", "FAIL", "Error %", "Average", "Min", "Max", "Median", "90th pct", "95th pct", "99th pct", "Transactions/s", "Received", "Sent"], "items": [{"data": ["GET /api/internal/menu-siklus/{id}/kebutuhan-bahan", 450, 0, 0.0, 254.93777777777788, 240, 631, 252.0, 261.0, 263.0, 424.98000000000275, 10.848863280214085, 9.375037669664168, 5.064215476506184], "isController": false}, {"data": ["GET /api/bahan-baku", 600, 0, 0.0, 261.533333333333, 241, 858, 253.0, 263.0, 268.0, 589.0, 10.578838796128144, 110.12600457644974, 3.998057240333586], "isController": false}, {"data": ["GET /api/bahan-baku/{id}", 599, 0, 0.0, 257.89315525876464, 240, 811, 252.0, 262.0, 268.0, 574.0, 10.611536281179138, 8.558416042198129, 4.093317217837656], "isController": false}, {"data": ["GET /api/kelompok/{id}", 520, 0, 0.0, 259.96346153846133, 241, 728, 251.5, 261.0, 263.95, 639.2799999999988, 10.157043519024922, 6.971846707994765, 3.878324234315181], "isController": false}, {"data": ["GET /api/menu/statistik (bulanan)", 507, 0, 0.0, 263.97041420118336, 243, 671, 258.0, 269.0, 276.59999999999997, 609.6800000000001, 10.160524259003186, 16.241753654882864, 4.1277129802200445], "isController": false}, {"data": ["GET /api/menu/statistik (kuartalan)", 489, 0, 0.0, 266.8118609406955, 243, 662, 257.0, 270.0, 282.0, 620.5000000000001, 10.05883078948451, 8.829680621837332, 4.1060461621137945], "isController": false}, {"data": ["GET /api/internal/menu-siklus/{id}", 451, 0, 0.0, 262.13082039911274, 240, 647, 252.0, 262.0, 266.0, 602.96, 9.827849204619742, 5.632397104488995, 4.434049152865548], "isController": false}, {"data": ["GET /api/resep", 582, 0, 0.0, 533.5687285223372, 259, 1114, 516.0, 540.0, 587.8000000000002, 1053.3599999999997, 10.497835497835498, 234.2315805938853, 3.916184726731602], "isController": false}, {"data": ["GET /api/internal/bahan-baku", 461, 0, 0.0, 256.6550976138828, 241, 642, 252.0, 262.8, 266.0, 575.66, 9.755581419955561, 91.49513361681304, 4.315701546132684], "isController": false}, {"data": ["GET /api/kelompok", 544, 0, 0.0, 257.0073529411764, 240, 726, 252.0, 262.0, 266.0, 574.0, 10.373364860226536, 15.731069562564358, 3.900142061706266], "isController": false}, {"data": ["GET / (Beranda)", 600, 0, 0.0, 323.47666666666686, 241, 1506, 256.0, 509.9, 521.0, 614.9200000000001, 10.52502324275966, 6.361060922342871, 3.8338219429192906], "isController": false}, {"data": ["GET /api/resep/{id}", 562, 0, 0.0, 260.4110320284696, 242, 770, 253.0, 263.0, 272.0, 606.07, 10.471399291969442, 16.10432897219117, 3.9881305897149244], "isController": false}]}, function(index, item){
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
    createTable($("#top5ErrorsBySamplerTable"), {"supportsControllersDiscrimination": false, "overall": {"data": ["Total", 6365, 0, "", "", "", "", "", "", "", "", "", ""], "isController": false}, "titles": ["Sample", "#Samples", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors"], "items": [{"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}]}, function(index, item){
        return item;
    }, [[0, 0]], 0);

});
