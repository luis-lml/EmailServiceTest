pipeline {
    agent any

    tools {
        jdk 'JDK17'
        maven 'Maven3'
    }

    options {
        disableConcurrentBuilds()
        timeout(time: 15, unit: 'MINUTES')
        buildDiscarder(logRotator(daysToKeepStr: '30', numToKeepStr: '20'))
    }

    parameters {
        choice(name: 'BROWSER', choices: ['firefox', 'chrome'], description: 'Browser for Selenium')
        choice(name: 'ENVIRONMENT', choices: ['dev', 'qa'], description: 'Yahoo test account')
        choice(name: 'SUITE', choices: ['smoke', 'regression'],
               description: 'Smoke checks login. Regression creates a draft and sends email.')
    }

    stages {
        stage('Verify environment') {
            steps {
                script {
                    if (!(params.BROWSER in ['firefox', 'chrome']) ||
                        !(params.ENVIRONMENT in ['dev', 'qa']) ||
                        !(params.SUITE in ['smoke', 'regression'])) {
                        error('Invalid browser, environment or suite')
                    }
                    currentBuild.description = "${params.SUITE} / ${params.BROWSER} / ${params.ENVIRONMENT}"
                }
                sh 'mvn --version'
                sh 'mvn -B -ntp clean test-compile'
            }
        }

        stage('Run TestNG') {
            environment {
                TEST_BROWSER = "${params.BROWSER}"
                TEST_ENV = "${params.ENVIRONMENT}"
                TEST_SUITE = "${params.SUITE}"
            }
            steps {
                withCredentials([file(credentialsId: "yahoo-${params.ENVIRONMENT}-properties",
                                      variable: 'YAHOO_TEST_DATA_FILE')]) {
                    sh '''
                        set +x
                        test -s "$YAHOO_TEST_DATA_FILE"
                        mvn -B -ntp test -Dheadless=true -DfailIfNoTests=true \\
                            -Dbrowser="$TEST_BROWSER" -Denv="$TEST_ENV" \\
                            -Dsurefire.suiteXmlFiles="src/test/resources/suites/${TEST_SUITE}test.xml"
                    '''
                }
            }
            post {
                always {
                    archiveArtifacts artifacts: 'target/screenshots/*.png', allowEmptyArchive: true
                    junit testResults: 'target/surefire-reports/TEST-*.xml', skipPublishingChecks: true
                }
            }
        }
    }
}
