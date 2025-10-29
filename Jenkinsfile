/*
================================================================================
Jenkinsfile — CI/CD (dev → staging → prod)
Adaptado para:
 - Artefacto: psoft-g1-0.0.1-SNAPSHOT.jar
 - Repo: https://github.com/DiogoMPR/1220812_1221033_2526
================================================================================
*/

pipeline {
    agent any

    environment {
        BRANCH = "${env.GIT_BRANCH ?: env.BRANCH_NAME}"

        ARTIFACT_NAME = "psoft-g1-0.0.1-SNAPSHOT.jar"
        ARTIFACT_GLOB = "target/${ARTIFACT_NAME}"

        GIT_CRED = "git-creds"
        DEPLOY_KEY = "ssh-vm-key"

        DEPLOY_HOST = "51.107.5.1"
        DEPLOY_USER = "azureuser"
        DEPLOY_PATH = "/home/azureuser/1220812_1221033_2425"

        REPO_HTTPS = "https://github.com/DiogoMPR/1220812_1221033_2526.git"
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm
                echo "🚀 Branch atual: ${BRANCH}"
            }
        }

        stage('Tests (Unit + Mutation)') {
            steps {
                script {
                    if (isUnix()) {
                        sh '''
                            echo "=== Unit Tests ==="
                            mvn -B test -Dtest="!*IntegrationTest"
                            # echo "=== Mutation Tests (PIT) ==="
                            # mvn -B org.pitest:pitest-maven:mutationCoverage
                        '''
                    } else {
                        bat '''
                            echo === Unit Tests ===
                            mvn -B test -Dtest="!*IntegrationTest"
                            REM echo === Mutation Tests (PIT) ===
                            REM mvn -B org.pitest:pitest-maven:mutationCoverage
                        '''
                    }
                }
            }
            post {
                always {
                    junit '**/target/surefire-reports/*.xml'
                    // publishHTML([allowMissing: true,
                    //     keepAll: true,
                    //     alwaysLinkToLastBuild: true,
                    //     reportDir: 'target/pit-reports',
                    //     reportFiles: 'index.html',
                    //     reportName: 'Mutation Test Report'])
                }
            }
        }

        stage('Build & Packaging') {
            steps {
                script {
                    echo "📦 Building JAR"
                    if (isUnix()) {
                        sh 'mvn -B -DskipTests clean package'
                    } else {
                        bat 'mvn -B -DskipTests clean package'
                    }
                }
            }
            post {
                success {
                    archiveArtifacts artifacts: "${ARTIFACT_GLOB}", fingerprint: true
                }
            }
        }

        stage('Integration Tests') {
            steps {
                script {
                    if (isUnix()) {
                        sh '''
                            echo "=== Integration Tests (IntegrationTest suffix) ==="
                            mvn -B test -Dtest="*IntegrationTest"
                        '''
                    } else {
                        bat '''
                            echo "=== Integration Tests (IntegrationTest suffix) ==="
                            mvn -B test -Dtest="*IntegrationTest"
                        '''
                    }
                }
            }
            post {
                always {
                    script {
                        catchError(buildResult: 'SUCCESS', stageResult: 'SUCCESS') {
                            junit '**/target/surefire-reports/*.xml'
                        }
                    }
                }
            }
        }

        stage('Performance Tests (staging only)') {
            when { branch 'staging' }
            steps {
                echo "⚙️ Performance tests (staging) — to be implemented"
            }
            post {
                always {
                    echo "Performance tests finalizados (placeholder)"
                }
            }
        }

        stage('Smoke Tests (Postman)') {
            when { anyOf { branch 'prod' } }
            steps {
                echo "🧪 Running Postman Smoke Tests (Newman)..."
                script {
                    if (isUnix()) {
                        sh '''
                            mkdir -p newman
                            for f in "Author Tests" "Book Test" "Lending Tests" "Reader Tests"; do
                                echo "Running $f..."
                                newman run "src/main/resources/assets/$f.postman_collection.json" \
                                    --reporters cli,junitfull \
                                    --reporter-junitfull-export "newman/${f// /-}-report.xml" || echo "$f completed (some may have failed)."
                            done
                        '''
                    } else {
                        bat '''
                            if not exist newman mkdir newman
                        '''
                        bat '''
                            echo Running Author Tests...
                            newman run "src\\main\\resources\\assets\\Author Tests.postman_collection.json" ^
                                --reporters cli,junitfull ^
                                --reporter-junitfull-export newman\\author-report.xml || echo Author tests completed.
                        '''
                        bat '''
                            echo Running Book Tests...
                            newman run "src\\main\\resources\\assets\\Book Test.postman_collection.json" ^
                                --reporters cli,junitfull ^
                                --reporter-junitfull-export newman\\book-report.xml || echo Book tests completed.
                        '''
                        bat '''
                            echo Running Lending Tests...
                            newman run "src\\main\\resources\\assets\\Lending Tests.postman_collection.json" ^
                                --reporters cli,junitfull ^
                                --reporter-junitfull-export newman\\lending-report.xml || echo Lending tests completed.
                        '''
                        bat '''
                            echo Running Reader Tests...
                            newman run "src\\main\\resources\\assets\\Reader Tests.postman_collection.json" ^
                                --reporters cli,junitfull ^
                                --reporter-junitfull-export newman\\reader-report.xml || echo Reader tests completed.
                        '''
                    }
                }
            }
        }

        stage('Auto Merge') {
            steps {
                script {
                    withCredentials([usernamePassword(credentialsId: "${GIT_CRED}",
                        usernameVariable: 'GIT_USER', passwordVariable: 'GIT_TOKEN')]) {

                        if (BRANCH == 'dev') {
                            echo "🔀 Merge automático: dev → staging"
                            if (isUnix()) {
                                sh """
                                    git config user.email "jenkins@ci"
                                    git config user.name "Jenkins CI"
                                    git fetch origin
                                    git checkout staging || git checkout -b staging origin/staging
                                    git merge --no-edit origin/dev
                                    git push https://${GIT_USER}:${GIT_TOKEN}@${REPO_HTTPS.replace('https://','')} staging
                                """
                            } else {
                                bat """
                                    git config user.email "jenkins@ci"
                                    git config user.name "Jenkins CI"
                                    git fetch origin
                                    git checkout staging || git checkout -b staging origin/staging
                                    git merge --no-edit origin/dev
                                    git push https://${GIT_USER}:${GIT_TOKEN}@${REPO_HTTPS.replace('https://','')} staging
                                """
                            }
                        } else if (BRANCH == 'staging') {
                            echo "🔀 Merge automático: staging → prod"
                            if (isUnix()) {
                                sh """
                                    git config user.email "jenkins@ci"
                                    git config user.name "Jenkins CI"
                                    git fetch origin
                                    git checkout prod || git checkout -b prod origin/prod
                                    git pull origin prod
                                    git merge --no-edit origin/staging
                                    git push https://${GIT_USER}:${GIT_TOKEN}@${REPO_HTTPS.replace('https://','')} prod
                                """
                            } else {
                                bat """
                                    git config user.email "jenkins@ci"
                                    git config user.name "Jenkins CI"
                                    git fetch origin
                                    git checkout prod || git checkout -b prod origin/prod
                                    git pull origin prod
                                    git merge --no-edit origin/staging
                                    git push https://${GIT_USER}:${GIT_TOKEN}@${REPO_HTTPS.replace('https://','')} prod
                                """
                            }
                        } else {
                            echo "ℹ️ Branch ${BRANCH}: sem merge automático."
                        }
                    }
                }
            }
        }

        stage('Deploy') {
            steps {
                script {
                    if (BRANCH == 'staging') {
                        echo "🚀 Deploy LOCALHOST (staging)"
                        if (isUnix()) {
                            sh '''
                                docker stop lms-app || true
                                docker rm lms-app || true
                                docker build -t lms-app:latest .
                                docker run -d --name lms-app -p 8080:8080 lms-app:latest
                            '''
                        } else {
                            bat '''
                                echo === STOP ===
                                docker stop lms-app || exit 0
                                echo === RM ===
                                docker rm lms-app || exit 0
                                echo === BUILD ===
                                docker build -t lms-app:latest .
                                echo === RUN ===
                                docker run -d --name lms-app -p 8080:8080 lms-app:latest
                            '''
                        }
                    } else if (BRANCH == 'prod') {
                        echo "🚀 Deploy remoto (prod)"
                        sshagent (credentials: ["${DEPLOY_KEY}"]) {
                            if (isUnix()) {
                                sh """
                                    scp target/${ARTIFACT_NAME} ${DEPLOY_USER}@${DEPLOY_HOST}:${DEPLOY_PATH}/app.jar
                                    scp Dockerfile ${DEPLOY_USER}@${DEPLOY_HOST}:${DEPLOY_PATH}/Dockerfile
                                    ssh ${DEPLOY_USER}@${DEPLOY_HOST} '
                                        cd ${DEPLOY_PATH} &&
                                        docker stop lms-app || true &&
                                        docker rm lms-app || true &&
                                        docker build -t lms-app:latest . &&
                                        docker run -d --name lms-app -p 8080:8080 lms-app:latest
                                    '
                                """
                            } else {
                                bat """
                                    scp target\\${ARTIFACT_NAME} ${DEPLOY_USER}@${DEPLOY_HOST}:${DEPLOY_PATH}/app.jar
                                    scp Dockerfile ${DEPLOY_USER}@${DEPLOY_HOST}:${DEPLOY_PATH}/Dockerfile
                                    ssh ${DEPLOY_USER}@${DEPLOY_HOST} "cd ${DEPLOY_PATH} && docker stop lms-app || true && docker rm lms-app || true && docker build -t lms-app:latest . && docker run -d --name lms-app -p 8080:8080 lms-app:latest"
                                """
                            }
                        }
                    } 
                }
            }
        }

        stage('Docker Deploy') {
            steps {
                script {
                    if (isUnix()) {
                        sh '''
                            docker stop lms-app || true
                            docker rm lms-app || true
                            docker build -t lms-app:latest .
                            docker run -d --name lms-app -p 8080:8080 lms-app:latest
                        '''
                    } else {
                        bat '''
                            docker stop lms-app || exit 0
                            docker rm lms-app || exit 0
                            docker build -t lms-app:latest .
                            docker run -d --name lms-app -p 8080:8080 lms-app:latest
                        '''
                    }
                }
            }
        }

        stage('Report') {
            steps {
                echo "📦 Publicando relatórios finais..."
                publishHTML([allowMissing: true, alwaysLinkToLastBuild: true, keepAll: true,
                    reportDir: 'target/pit-reports', reportFiles: 'index.html', reportName: 'Mutation (PIT)'])
                publishHTML([allowMissing: true, alwaysLinkToLastBuild: true, keepAll: true,
                    reportDir: 'newman', reportFiles: '*.xml', reportName: 'Smoke Tests (Newman)'])
            }
        }
    }

    post {
        success {
            echo "✅ Pipeline concluída com sucesso para branch ${BRANCH}"
        }
        failure {
            echo "❌ Pipeline falhou para branch ${BRANCH}"
        }
    }
}