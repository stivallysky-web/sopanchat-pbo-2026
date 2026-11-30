pipeline {
    agent any

    tools {
        maven 'Maven-3'
        jdk 'JDK-17'
    }

    options {
        timeout(time: 30, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    environment {
        APP_NAME = 'sopanchat-del'
        JAR_FILE = 'target/sopanchat-del.jar'
        SERVER_PORT = '8080'
    }

    stages {
        stage('1. Checkout Code') {
            steps {
                checkout scm
            }
        }

        stage('2. Compile & Unit Test (PBO JUnit)') {
            steps {
                sh 'mvn -B clean test -Dspring.profiles.active=test'
            }
            post {
                always {
                    junit '**/target/surefire-reports/*.xml'
                }
            }
        }

        stage('3. Build Executable JAR') {
            steps {
                sh 'mvn -B package -DskipTests'
            }
        }

        stage('4. Archive Artifact') {
            steps {
                archiveArtifacts artifacts: "${JAR_FILE}", fingerprint: true
            }
        }

        stage('5. Deploy Application') {
            steps {
                sh '''
                    echo "Menghentikan instance lama jika berjalan..."
                    pkill -f "sopanchat-del.jar" || true
                    sleep 2
                    echo "Menjalankan SopanChat IT Del di background..."
                    nohup java -jar target/sopanchat-del.jar --server.port=${SERVER_PORT} > app.log 2>&1 &
                    sleep 3
                    echo "Deploy selesai di port ${SERVER_PORT}"
                '''
            }
        }
    }

    post {
        success {
            echo 'Pipeline SopanChat IT Del BERHASIL dijalankan & di-deploy!'
        }
        failure {
            echo 'Pipeline GAGAL. Periksa log unit test atau kompilasi Maven.'
        }
    }
}
