pipeline {
    agent any

    options {
        timestamps()
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    environment {
        SELENIUM_DIR = 'selenium-framework'
        CYPRESS_DIR  = 'cypress-framework'
        JMETER_DIR   = 'jmeter'
        HEADLESS     = 'true'
    }

    stages {
        stage('Stage 1 - Checkout') {
            steps {
                echo 'Preparing AcademyBugs STQA Case Study 47 workspace...'
                checkout scm
            }
        }

        stage('Stage 2 - Environment Setup') {
            steps {
                sh '''
                    echo "=== Verifying Build & Test Tooling ==="
                    java -version
                    mvn -version
                    node -v
                    npm -v
                    if command -v jmeter >/dev/null 2>&1; then
                        jmeter --version
                    else
                        echo "WARNING: Apache JMeter CLI not found on PATH; Stage 5 will skip live CLI execution."
                    fi
                '''
            }
        }

        stage('Stage 3 - Selenium Tests') {
            steps {
                catchError(buildResult: 'UNSTABLE', stageResult: 'FAILURE') {
                    dir("${SELENIUM_DIR}") {
                        sh 'mvn clean test -Dheadless=${HEADLESS}'
                    }
                }
            }
        }

        stage('Stage 4 - Cypress Tests') {
            steps {
                catchError(buildResult: 'UNSTABLE', stageResult: 'FAILURE') {
                    dir("${CYPRESS_DIR}") {
                        sh '''
                            npm ci || npm install
                            npm test || env -u ELECTRON_RUN_AS_NODE npx cypress run
                        '''
                    }
                }
            }
        }

        stage('Stage 5 - JMeter Tests') {
            steps {
                catchError(buildResult: 'UNSTABLE', stageResult: 'FAILURE') {
                    dir("${JMETER_DIR}") {
                        sh '''
                            mkdir -p results reports
                            if command -v jmeter >/dev/null 2>&1; then
                                rm -rf results/*.jtl reports/*-report
                                echo "Running conservative baseline test against public target..."
                                jmeter -n -t scenarios/baseline-test.jmx \
                                    -l results/baseline-results.jtl \
                                    -e -o reports/baseline-report

                                echo "NOTE: stress-test.jmx is restricted to local/staging mock ONLY; never run against public academybugs.com."
                            else
                                echo "JMeter CLI unavailable on this agent; validated JMX files retained in jmeter/scenarios/."
                            fi
                        '''
                    }
                }
            }
        }

        stage('Stage 6 - Report Generation') {
            steps {
                sh '''
                    echo "=== Collecting Generated Reports and Evidence ==="
                    ls -lh reports/extent-reports/ || true
                    ls -lh selenium-framework/screenshots/ || true
                    ls -lh selenium-framework/logs/ || true
                    ls -lh cypress-framework/cypress/screenshots/ || true
                    ls -lh jmeter/results/ jmeter/reports/ || true
                '''
            }
        }

        stage('Stage 7 - Archive Artifacts') {
            steps {
                archiveArtifacts artifacts: 'reports/extent-reports/**, selenium-framework/screenshots/**, selenium-framework/logs/**, selenium-framework/test-output/**, cypress-framework/cypress/screenshots/**, cypress-framework/cypress/videos/**, jmeter/results/**, jmeter/reports/**',
                                 allowEmptyArchive: true,
                                 fingerprint: true
            }
        }

        stage('Stage 8 - Final Result') {
            steps {
                script {
                    echo "Pipeline execution completed with result: ${currentBuild.currentResult}"
                }
            }
        }
    }

    post {
        always {
            echo 'Preserved reports, logs, screenshots, and TestNG/Extent outputs.'
            junit allowEmptyResults: true, testResults: 'selenium-framework/test-output/junitreports/*.xml'
        }
        success {
            echo 'SUCCESS: All automated stages passed cleanly.'
        }
        unstable {
            echo 'UNSTABLE: One or more tests failed (e.g., intentionally seeded AcademyBugs defects exposed). Review archived ExtentReport and screenshots.'
        }
        failure {
            echo 'FAILURE: Pipeline encountered an unexpected build/execution error. Check Jenkins console logs and archived artifacts.'
        }
        cleanup {
            echo 'Jenkins post-build cleanup complete (execution evidence preserved in archived artifacts).'
        }
    }
}
