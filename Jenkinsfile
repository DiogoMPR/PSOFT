/*
================================================================================
Jenkinsfile — CI/CD (dev → staging → prod)
Adaptado para:
 - Artefacto: psoft-g1-0.0.1-SNAPSHOT.jar
 - Repo: https://github.com/DiogoMPR/1220812_1221033_2526
================================================================================

⚠️ Antes de usar: substituir os IDs de credenciais no Jenkins (git-creds, ssh-vm-key)
================================================================================
*/

pipeline {
    agent any

    environment {
        BRANCH = "${env.GIT_BRANCH ?: env.BRANCH_NAME}"

        // Nome do artefacto (JAR)
        ARTIFACT_NAME = "psoft-g1-0.0.1-SNAPSHOT.jar"
        ARTIFACT_GLOB = "target/${ARTIFACT_NAME}"

        // Credenciais Jenkins (criar conforme instruções abaixo)
        GIT_CRED = "git-creds"        // ✅ substituir pelo ID que criares
        DEPLOY_KEY = "ssh-vm-key"     // ✅ substituir pelo ID que criares (SSH private key)

        // VM Prod (ajusta se necessário)
        DEPLOY_HOST = "51.107.5.1"     // ✅ IP da VM de produção
        DEPLOY_USER = "azureuser"      // ✅ username SSH na VM
        DEPLOY_PATH = "/home/azureuser/app" // ✅ pasta destino na VM

        // Repo HTTPS (usado para git push automático)
        REPO_HTTPS = "https://github.com/DiogoMPR/1220812_1221033_2526.git"
    }

    stages {
        // 1) Checkout
        stage('Checkout') {
            steps {
                checkout scm
                echo "Branch atual: ${BRANCH}"
            }
        }

        // 2) Tests: Unit + Mutation
        stage('Tests (Unit + Mutation)') {
            steps {
                script {
                    if (isUnix()) {
                        sh '''
                          echo "=== Unit Tests ==="
                          mvn -B test
                          echo "=== Mutation Tests (PIT) ==="
                          mvn -B org.pitest:pitest-maven:mutationCoverage
                        '''
                    } else {
                        bat '''
                          echo === Unit Tests ===
                          mvn -B test
                          echo === Mutation Tests (PIT) ===
                          mvn -B org.pitest:pitest-maven:mutationCoverage
                        '''
                    }
                }
            }
            post {
                always {
                    junit '**/target/surefire-reports/*.xml'
                    publishHTML([allowMissing: true,
                                 reportDir: 'target/pit-reports',
                                 reportFiles: 'index.html',
                                 reportName: 'Mutation Test Report'])
                }
            }
        }

        // 3) Build & Packaging (após testes unitários + mutation)
        stage('Build & Packaging') {
            steps {
                script {
                    echo "📦 Building (skip tests)"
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

        // 4) Integration Tests (Failsafe) + Verification (JaCoCo)
        stage('Integration & Verification Tests') {
            steps {
                script {
                    if (isUnix()) {
                        sh '''
                          echo "=== Integration Tests (Failsafe) ==="
                          mvn -B failsafe:integration-test failsafe:verify
                          echo "=== JaCoCo report ==="
                          mvn -B jacoco:report
                        '''
                    } else {
                        bat '''
                          echo === Integration Tests (Failsafe) ===
                          mvn -B failsafe:integration-test failsafe:verify
                          echo === JaCoCo report ===
                          mvn -B jacoco:report
                        '''
                    }
                }
            }
            post {
                always {
                    junit '**/target/failsafe-reports/*.xml'
                    publishHTML([allowMissing: true,
                                 reportDir: 'target/site/jacoco',
                                 reportFiles: 'index.html',
                                 reportName: 'Coverage Report (JaCoCo)'])
                }
            }
        }

        // 5) Performance tests (só staging) — placeholder a substituir pelo teu comando (JMeter/Gatling)
        stage('Performance Tests (staging only)') {
            when { branch 'staging' }
            steps {
                echo "⚙️ Performance tests (staging) — substitui pelo comando real"
                script {
                    if (isUnix()) sh 'echo "Placeholder performance tests"'
                    else bat 'echo Placeholder performance tests'
                }
            }
            post {
                always {
                    echo "Performance tests finalizados (sem relatórios específicos)."
                }
            }
        }

        // 6) Smoke tests (só prod) — executa antes do deploy (podes mover depois do deploy se preferires)
        stage('Smoke Tests (prod only)') {
            when { branch 'prod' }
            steps {
                echo "🧪 Smoke tests (prod) — quick check (substitui com checks reais)"
                script {
                    if (isUnix()) {
                        sh 'curl -I http://${DEPLOY_HOST}:8080 || echo "no response yet"'
                    } else {
                        bat 'curl -I http://%DEPLOY_HOST%:8080 || echo no response yet'
                    }
                }
            }
        }

        // 7) Auto Merge (dev->staging ; staging->prod) — usa token GitHub
        stage('Auto Merge') {
            steps {
                script {
                    withCredentials([usernamePassword(
                        credentialsId: "${GIT_CRED}",
                        usernameVariable: 'GIT_USER',
                        passwordVariable: 'GIT_TOKEN')]) {

                        if (BRANCH == 'dev') {
                            echo "🔀 Merge automático: dev -> staging"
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
                                  git push https://%GIT_USER%:%GIT_TOKEN%@${REPO_HTTPS.replace('https://','')} staging
                                """
                            }
                        } else if (BRANCH == 'staging') {
                            echo "🔀 Merge automático: staging -> prod"
                            if (isUnix()) {
                                sh """
                                  git config user.email "jenkins@ci"
                                  git config user.name "Jenkins CI"
                                  git fetch origin
                                  git checkout prod || git checkout -b prod origin/prod
                                  git merge --no-edit origin/staging
                                  git push https://${GIT_USER}:${GIT_TOKEN}@${REPO_HTTPS.replace('https://','')} prod
                                """
                            } else {
                                bat """
                                  git config user.email "jenkins@ci"
                                  git config user.name "Jenkins CI"
                                  git fetch origin
                                  git checkout prod || git checkout -b prod origin/prod
                                  git merge --no-edit origin/staging
                                  git push https://%GIT_USER%:%GIT_TOKEN%@${REPO_HTTPS.replace('https://','')} prod
                                """
                            }
                        } else {
                            echo "ℹ️ Branch ${BRANCH}: sem merge automático."
                        }
                    }
                }
            }
        }

        // 8) Deploy
        //    - staging pipeline: deploy LOCALHOST (staging) APÓS o merge ter ocorrido e a pipeline de staging ser executada
        //    - prod pipeline: deploy remoto para VM (apenas no final da pipeline prod)
        //    - dev pipeline: NÃO faz deploy
        stage('Deploy') {
            steps {
                script {
                    if (BRANCH == 'staging') {
                        echo "🚀 Deploy LOCALHOST (staging) — executado apenas na pipeline STAGING"
                        if (isUnix()) {
                            sh '''
                              pkill -f "${ARTIFACT_NAME}" || true
                              nohup java -jar target/${ARTIFACT_NAME} > app-staging.log 2>&1 &
                            '''
                        } else {
                            bat """
                              REM Windows example
                              start /B java -jar target\\${ARTIFACT_NAME} > app-staging.log 2>&1
                            """
                        }
                    } else if (BRANCH == 'prod') {
                        echo "🚀 Deploy REMOTO (prod) — executado apenas na pipeline PROD"
                        sshagent (credentials: ["${DEPLOY_KEY}"]) {
                            sh """
                              scp -o StrictHostKeyChecking=no target/${ARTIFACT_NAME} ${DEPLOY_USER}@${DEPLOY_HOST}:${DEPLOY_PATH}/app.jar
                              ssh ${DEPLOY_USER}@${DEPLOY_HOST} 'pkill -f app.jar || true; nohup java -jar ${DEPLOY_PATH}/app.jar > ${DEPLOY_PATH}/app.log 2>&1 &'
                            """
                        }
                    } else {
                        echo "ℹ️ Branch ${BRANCH}: sem deploy (dev ou branch de teste)."
                    }
                }
            }
        }

        // 9) Report final
        stage('Report') {
            steps {
                echo "📊 Publicando relatórios finais (JaCoCo / PIT)..."
                publishHTML([allowMissing: true, alwaysLinkToLastBuild: true, keepAll: true,
                             reportDir: 'target/site/jacoco', reportFiles: 'index.html', reportName: 'Coverage (JaCoCo)'])
                publishHTML([allowMissing: true, alwaysLinkToLastBuild: true, keepAll: true,
                             reportDir: 'target/pit-reports', reportFiles: 'index.html', reportName: 'Mutation (PIT)'])
            }
        }
    } // stages

    post {
        success { echo "✅ Pipeline concluída com sucesso (branch ${BRANCH})" }
        failure { echo "❌ Pipeline falhou (branch ${BRANCH}) — ver console e relatórios" }
    }
}
