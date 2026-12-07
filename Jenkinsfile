pipeline {
    agent any

    environment {
        APP_PORT = '8080'
        DB_HOST = 'localhost'
        DB_PORT = '5432'
        DB_DATABASE = 'werinho_rent'
        DB_USERNAME = 'postgres'
        DB_PASSWORD = 'ci-test-password'
        ROOT_USERNAME = 'admin'
        ROOT_PASSWORD = 'ci-root-password'
        UPLOAD_DIR = 'uploads'
        OPENAI_ENDPOINT = 'https://delcom.org/api/v1'
        OPENAI_KEY = 'ci-dummy-key'
        OPENAI_MODEL = 'deepseek-v4-flash'
    }

    stages {
        stage('Environment Check') {
            steps {
                sh '''
                    java -version
                    chmod +x ./mvnw
                '''
            }
        }

        stage('Build & Test') {
            steps {
                sh './mvnw -B -Dmaven.repo.local="${WORKSPACE}/.m2/repository" -Daether.syncContext.named.factory=rwlock-local clean verify'
            }
        }

        stage('Coverage (Jacoco)') {
            steps {
                script {
                    try {
                        jacoco execPattern: 'target/jacoco.exec',
                               classPattern: 'target/classes',
                               sourcePattern: 'src/main/java',
                               exclusionPattern: '**/framework/view/**,**/framework/auth/**,**/App.class'
                    } catch (Throwable e) {
                        echo "Plugin JaCoCo tidak tersedia di Jenkins, melewati step jacoco: ${e.message}"
                    }

                    try {
                        publishHTML(target: [
                            reportDir: 'target/site/jacoco',
                            reportFiles: 'index.html',
                            reportName: 'Jacoco Coverage Report',
                            allowMissing: true
                        ])
                    } catch (Throwable e) {
                        echo "Plugin HTML Publisher tidak tersedia di Jenkins, melewati publishHTML: ${e.message}"
                    }
                }
            }
        }

        stage('Trivy Scan') {
            steps {
                sh '''
                    if command -v trivy >/dev/null 2>&1; then
                        trivy fs --exit-code 0 --severity HIGH,CRITICAL --format table .
                    else
                        echo "Trivy tidak terpasang di agent Jenkins, melewati tahap scan."
                    fi
                '''
            }
        }

        stage('Package') {
            steps {
                sh './mvnw -B -Dmaven.repo.local="${WORKSPACE}/.m2/repository" -Daether.syncContext.named.factory=rwlock-local -DskipTests package'
                archiveArtifacts artifacts: 'target/*.jar', fingerprint: true, allowEmptyArchive: true
            }
        }

        stage('Publish') {
            when {
                anyOf { branch 'main'; branch 'master' }
            }
            steps {
                echo 'Publikasikan artefak ke registry/repositori (sesuaikan dengan lingkungan Anda).'
            }
        }

        stage('Deploy') {
            when {
                anyOf { branch 'main'; branch 'master' }
            }
            steps {
                echo 'Deploy ke server target (sesuaikan dengan lingkungan Anda).'
            }
        }
    }

    post {
        always {
            script {
                try {
                    junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
                } catch (Throwable e) {
                    echo "Plugin JUnit tidak tersedia di Jenkins: ${e.message}"
                }
            }
            deleteDir()
        }
    }
}
