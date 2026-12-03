pipeline {
    agent any

    tools {
        maven 'maven-3.10.2'
        jdk 'jdk-25'
    }

    environment {
        APP_PORT = '8080'
        DB_HOST = 'localhost'
        DB_PORT = '5432'
        DB_DATABASE = 'werinho_rent'
        DB_USERNAME = 'postgres'
        DB_PASSWORD = credentials('werinho-db-password')
        ROOT_USERNAME = 'admin'
        ROOT_PASSWORD = credentials('werinho-root-password')
        UPLOAD_DIR = 'uploads'
        OPENAI_ENDPOINT = 'https://delcom.org/api/v1'
        OPENAI_KEY = credentials('werinho-openai-key')
        OPENAI_MODEL = 'nama-model'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build & Test') {
            steps {
                sh './mvnw -B clean verify'
            }
        }

        stage('Coverage (Jacoco)') {
            steps {
                jacoco execPattern: 'target/jacoco.exec',
                       classPattern: 'target/classes',
                       sourcePattern: 'src/main/java',
                       exclusionPattern: '**/framework/view/**,**/framework/auth/**,**/App.class'
                publishHTML(target: [
                    reportDir: 'target/site/jacoco',
                    reportFiles: 'index.html',
                    reportName: 'Jacoco Coverage Report',
                    allowMissing: false
                ])
            }
        }

        stage('Trivy Scan') {
            steps {
                sh 'trivy fs --exit-code 0 --severity HIGH,CRITICAL --format table .'
            }
        }

        stage('Package') {
            steps {
                sh './mvnw -B -DskipTests package -Pproduction'
                archiveArtifacts artifacts: 'target/*.jar', fingerprint: true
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
            junit 'target/surefire-reports/*.xml'
            cleanWs()
        }
    }
}
