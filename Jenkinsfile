pipeline {
    agent {
        label 'windows-java21-agent'
    }

    options {
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }

    /*
     * Вариант 4 (Jenkins): публикация HTML-отчёта Surefire через HTML Publisher Plugin.
     * Для отладки задания части 2 (JaCoCo, вариант 4) порог покрытия вынесен в параметр.
     */
    parameters {
        string(
            name: 'MIN_COVERAGE',
            defaultValue: '0.60',
            description: 'Минимальная доля покрытых строк (0.60 = 60%). Для негативного сценария укажите 0.99'
        )
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Toolchain') {
            steps {
                bat 'java -version'
                bat 'mvn -version'
                bat 'git --version'
            }
        }

        /* unit + integration + JaCoCo check (quality gate в Maven) */
        stage('Build and Verify') {
            steps {
                bat "mvn -B -ntp clean verify -Djacoco.minimum=${params.MIN_COVERAGE ?: '0.60'}"
            }
        }

        /* HTML-отчёт Surefire: target/site/surefire-report.html */
        stage('Generate Reports') {
            steps {
                bat 'mvn -B -ntp surefire-report:report-only'
                bat 'mvn -B -ntp jacoco:report'
            }
        }
    }

    post {
        always {
            junit(
                allowEmptyResults: true,
                testResults: 'target/surefire-reports/TEST-*.xml,target/failsafe-reports/TEST-*.xml'
            )

            /* HTML Publisher Plugin: ссылки "Surefire HTML Report" и "JaCoCo Report" на странице задания */
            publishHTML(target: [
                reportName           : 'Surefire HTML Report',
                reportDir            : 'target/site',
                reportFiles          : 'surefire-report.html',
                keepAll              : true,
                alwaysLinkToLastBuild: true,
                allowMissing         : true
            ])
            publishHTML(target: [
                reportName           : 'JaCoCo Report',
                reportDir            : 'target/site/jacoco',
                reportFiles          : 'index.html',
                keepAll              : true,
                alwaysLinkToLastBuild: true,
                allowMissing         : true
            ])

            archiveArtifacts(
                artifacts: 'target/surefire-reports/**,target/failsafe-reports/**,target/site/**',
                allowEmptyArchive: true
            )
        }
        success {
            archiveArtifacts(
                artifacts: 'target/task-manager-cicd-1.0.0.jar',
                fingerprint: true
            )
        }
        failure {
            echo 'Pipeline завершился с ошибкой. Изучите Console Output и отчёты.'
        }
    }
}
