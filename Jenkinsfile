pipeline {
    agent any

    environment {
        DOCKER_REGISTRY = 'your-registry.com'
        IMAGE_TAG = "${env.BUILD_NUMBER}"
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build Services') {
            parallel {
                stage('Auth Service') {
                    steps {
                        dir('auth-service') {
                            sh 'mvn clean package -DskipTests'
                        }
                    }
                }
                stage('Deployment Service') {
                    steps {
                        dir('deployment-service') {
                            sh 'mvn clean package -DskipTests'
                        }
                    }
                }
                stage('Audit Service') {
                    steps {
                        dir('audit-service') {
                            sh 'mvn clean package -DskipTests'
                        }
                    }
                }
                stage('Notification Service') {
                    steps {
                        dir('notification-service') {
                            sh 'mvn clean package -DskipTests'
                        }
                    }
                }
                stage('API Gateway') {
                    steps {
                        dir('api-gateway') {
                            sh 'mvn clean package -DskipTests'
                        }
                    }
                }
                stage('Frontend') {
                    steps {
                        dir('frontend') {
                            sh 'npm install && npm run build'
                        }
                    }
                }
            }
        }

        stage('Docker Build') {
            steps {
                sh 'docker-compose build'
            }
        }

        stage('Deploy') {
            steps {
                sh 'docker-compose down || true'
                sh 'docker-compose up -d'
            }
        }

        stage('Health Check') {
            steps {
                script {
                    sleep(30)
                    sh 'curl -f http://localhost:8080/actuator/health || exit 1'
                    sh 'curl -f http://localhost:8081/actuator/health || exit 1'
                    sh 'curl -f http://localhost:8082/actuator/health || exit 1'
                    sh 'curl -f http://localhost:8083/actuator/health || exit 1'
                    sh 'curl -f http://localhost:8084/actuator/health || exit 1'
                }
            }
        }
    }

    post {
        success { echo 'Deployment successful!' }
        failure {
            sh 'docker-compose logs --tail=50'
            echo 'Deployment failed. Check logs above.'
        }
        always { cleanWs() }
    }
}
