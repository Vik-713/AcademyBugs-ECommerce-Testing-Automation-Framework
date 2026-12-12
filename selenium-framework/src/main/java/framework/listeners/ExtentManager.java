package framework.listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import framework.utilities.ConfigReader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Configures and provides a shared ExtentReports instance writing to reports/extent-reports/ExtentReport.html
 * styled with a monochrome dark zinc/charcoal theme.
 */
public final class ExtentManager {

    private static final String CUSTOM_CSS = """
            body, html, .app, .layout, .vcontainer, .main-content, .test-wrapper, .test-content, .view, .dashboard-view, .container-fluid,
            body.dark .app, body.dark .layout, body.dark .vcontainer, body.dark .main-content, body.dark .test-wrapper {
                background-color: #0e1013 !important;
                color: #f4f4f5 !important;
                font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif !important;
                -webkit-font-smoothing: antialiased;
            }
            .header.navbar, .vheader, .side-nav, .side-nav-inner,
            body.dark .header, body.dark .side-nav, body.dark .side-nav-inner {
                background-color: #111215 !important;
                border-color: #222429 !important;
                box-shadow: none !important;
            }
            .side-nav {
                border-right: 1px solid #222429 !important;
            }
            .header.navbar {
                border-bottom: 1px solid #222429 !important;
            }
            .nav-logo .logo {
                background-image: none !important;
                display: flex !important;
                align-items: center !important;
                justify-content: center !important;
                width: 44px !important;
            }
            .nav-logo .logo::after {
                content: "QA";
                font-size: 11px;
                font-weight: 700;
                letter-spacing: 0.08em;
                color: #f4f4f5;
                background: #202227;
                border: 1px solid #30343d;
                padding: 4px 7px;
                border-radius: 6px;
            }
            .side-nav-menu .nav-item > a {
                color: #8b909a !important;
                border-radius: 8px !important;
                margin: 4px 8px !important;
                border: 1px solid transparent !important;
                transition: background-color 0.15s ease, color 0.15s ease;
            }
            .side-nav-menu .nav-item > a:hover,
            .side-nav-menu .nav-item.active > a,
            .side-nav-menu .nav-item > a.active {
                background-color: #202227 !important;
                border-color: #30343d !important;
                color: #f4f4f5 !important;
            }
            .card, .test-list, .test-list-wrapper, .test-list-item, .scrollable, .test-content-detail, .detail-body, .dropdown-menu,
            body.dark .card, body.dark .test-list, body.dark .test-list-wrapper, body.dark .dropdown-menu {
                background-color: #141619 !important;
                border: 1px solid #23262c !important;
                border-radius: 12px !important;
                box-shadow: none !important;
            }
            .test-list-wrapper, .scrollable, .test-list-item, .detail-body {
                border: none !important;
                border-radius: 0 !important;
            }
            .test-list {
                border-radius: 0 !important;
                border-top: none !important;
                border-bottom: none !important;
                border-left: none !important;
                border-right: 1px solid #222429 !important;
            }
            .test-content {
                border: none !important;
                padding: 14px !important;
            }
            .test-list-tools, .card-header, .detail-head, .test-detail .detail-head, .card-footer {
                background-color: #141619 !important;
                border-color: #222429 !important;
            }
            .test-list-tools {
                border-bottom: 1px solid #222429 !important;
            }
            .card-title, h1, h2, h3, h4, h5, h6, .test-item .name, .detail-head .info h5, .dashboard-view h3 {
                color: #f4f4f5 !important;
                font-weight: 600 !important;
            }
            .dashboard-view .card-body h3 {
                font-size: 28px !important;
                letter-spacing: -0.02em !important;
                font-variant-numeric: tabular-nums !important;
                margin-top: 6px !important;
            }
            .text-muted, .test-item .text-sm, .timestamp-col, td.timestamp-col, .card-body p, .card-footer small, .card-header p {
                color: #8b909a !important;
            }
            .dashboard-view .card-body > p, .card-header > p, .table thead th {
                font-size: 11px !important;
                text-transform: uppercase !important;
                letter-spacing: 0.06em !important;
                font-weight: 600 !important;
                color: #71717a !important;
            }
            .test-list-item {
                padding: 6px !important;
            }
            .test-list-item .test-item {
                background-color: transparent !important;
                border: 1px solid transparent !important;
                border-bottom: 1px solid #1e2025 !important;
                border-radius: 8px !important;
                margin-bottom: 2px !important;
            }
            .test-list-item .test-item:hover {
                background-color: #1a1c21 !important;
            }
            .test-list-item .test-item.active,
            .test-list-item .test-item.active:hover {
                background-color: #202228 !important;
                border: 1px solid #30343d !important;
                border-left: 2px solid #e4e4e7 !important;
            }
            .table, .table td, .table th, .table-bordered, .table-bordered td, .table-bordered th {
                color: #e4e4e7 !important;
                border-color: #222429 !important;
                background-color: transparent !important;
            }
            .table tbody tr:hover td {
                background-color: #191b20 !important;
            }
            tr.bg-gray, tr.bg-gray th {
                background-color: #181a1f !important;
                color: #71717a !important;
            }
            .badge, .badge-primary, .badge-default, .badge-pill, .badge-success, .badge-danger, .badge.log.info-bg {
                background-color: #1f2228 !important;
                border: 1px solid #2e323b !important;
                color: #d4d4d8 !important;
                font-weight: 500 !important;
                border-radius: 6px !important;
                box-shadow: none !important;
            }
            .badge.pass-bg, .pass-bg, .badge.log.pass-bg {
                background-color: rgba(228, 228, 231, 0.12) !important;
                border: 1px solid rgba(228, 228, 231, 0.25) !important;
                color: #f4f4f5 !important;
            }
            .badge.fail-bg, .fail-bg, .badge.log.fail-bg, .badge-danger.ne {
                background-color: rgba(248, 113, 113, 0.14) !important;
                border: 1px solid rgba(248, 113, 113, 0.30) !important;
                color: #fca5a5 !important;
            }
            .badge.skip-bg, .skip-bg, .badge.warning-bg, .warning-bg {
                background-color: rgba(251, 191, 36, 0.12) !important;
                border: 1px solid rgba(251, 191, 36, 0.26) !important;
                color: #fcd34d !important;
            }
            .text-pass { color: #f4f4f5 !important; }
            .text-fail { color: #fca5a5 !important; }
            a.linked, .tools a, .search-box a {
                color: #e4e4e7 !important;
            }
            a.linked:hover {
                color: #ffffff !important;
                text-decoration: underline !important;
            }
            input#search-tests, .form-control {
                background-color: #181a1f !important;
                border: 1px solid #262930 !important;
                color: #f4f4f5 !important;
                border-radius: 8px !important;
            }
            input#search-tests::placeholder {
                color: #71717a !important;
            }
            pre, code, textarea.code-block, .code-block {
                background-color: #0b0c0e !important;
                border: 1px solid #222429 !important;
                border-radius: 8px !important;
                color: #d4d4d8 !important;
            }
            .dropdown-item {
                color: #d4d4d8 !important;
            }
            .dropdown-item:hover {
                background-color: #202227 !important;
                color: #f4f4f5 !important;
            }
            .featherlight .featherlight-content {
                background: #141619 !important;
                border: 1px solid #2d3139 !important;
            }
            """;

    private static final String CUSTOM_JS = """
            (function() {
              function applyChartTheme() {
                if (typeof Chart === 'undefined' || !Chart.instances) return;
                Object.keys(Chart.instances).forEach(function(key) {
                  var chart = Chart.instances[key];
                  if (!chart || !chart.data || !chart.data.datasets) return;
                  chart.data.datasets.forEach(function(ds) {
                    if (chart.config.type === 'doughnut' || chart.config.type === 'pie') {
                      ds.backgroundColor = ['#e4e4e7', '#52525b', '#71717a', '#3f3f46', '#a1a1aa'];
                      ds.borderColor = '#141619';
                      ds.borderWidth = 2;
                    } else {
                      ds.backgroundColor = '#d4d4d8';
                      ds.borderColor = '#e4e4e7';
                    }
                  });
                  if (chart.options && chart.options.scales) {
                    ['xAxes', 'yAxes'].forEach(function(axisKey) {
                      if (Array.isArray(chart.options.scales[axisKey])) {
                        chart.options.scales[axisKey].forEach(function(ax) {
                          ax.gridLines = ax.gridLines || {};
                          ax.gridLines.color = '#222429';
                          ax.ticks = ax.ticks || {};
                          ax.ticks.fontColor = '#8b909a';
                        });
                      }
                    });
                  }
                  chart.update(0);
                });
              }

              function syncNavActive() {
                var navItems = document.querySelectorAll('.side-nav-menu .nav-item');
                navItems.forEach(function(item) {
                  item.addEventListener('click', function() {
                    navItems.forEach(function(n) { n.classList.remove('active'); });
                    item.classList.add('active');
                    setTimeout(applyChartTheme, 80);
                  });
                });
                if (navItems.length > 0 && !document.querySelector('.side-nav-menu .nav-item.active')) {
                  navItems[0].classList.add('active');
                }
              }

              window.addEventListener('load', function() {
                syncNavActive();
                setTimeout(applyChartTheme, 150);
              });
            })();
            """;

    private static ExtentReports extentReports;
    private static Path reportPath;

    private ExtentManager() {
    }

    public static synchronized ExtentReports getExtentReports() {
        if (extentReports == null) {
            reportPath = ConfigReader.resolveFrameworkPath(ConfigReader.get("report.path"));
            Path parentDir = reportPath.getParent();
            if (parentDir != null) {
                try {
                    Files.createDirectories(parentDir);
                } catch (IOException e) {
                    throw new IllegalStateException("Unable to create ExtentReport directory: " + parentDir, e);
                }
            }

            ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath.toFile());
            sparkReporter.config().setTheme(Theme.DARK);
            sparkReporter.config().setDocumentTitle("AcademyBugs STQA Automation Report");
            sparkReporter.config().setReportName("AcademyBugs Selenium TestNG Execution Report");
            sparkReporter.config().setTimeStampFormat("yyyy-MM-dd HH:mm:ss");
            sparkReporter.config().setCss(CUSTOM_CSS);
            sparkReporter.config().setJs(CUSTOM_JS);

            extentReports = new ExtentReports();
            extentReports.attachReporter(sparkReporter);
            extentReports.setSystemInfo("Application", "AcademyBugs E-Commerce");
            extentReports.setSystemInfo("Base URL", ConfigReader.get("base.url"));
            extentReports.setSystemInfo("Browser", ConfigReader.get("browser"));
            extentReports.setSystemInfo("Headless", String.valueOf(ConfigReader.getBoolean("headless")));
            extentReports.setSystemInfo("OS", System.getProperty("os.name"));
            extentReports.setSystemInfo("Java Version", System.getProperty("java.version"));
        }
        return extentReports;
    }

    public static Path getReportDirectory() {
        if (reportPath == null) {
            getExtentReports();
        }
        return reportPath.getParent();
    }

    public static synchronized void flushReports() {
        if (extentReports != null) {
            extentReports.flush();
        }
    }
}
