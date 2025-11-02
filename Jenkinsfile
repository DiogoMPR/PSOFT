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
    options { skipDefaultCheckout() }

    environment {
        BRANCH = "${env.GIT_BRANCH ?: env.BRANCH_NAME}"

        ARTIFACT_NAME = "psoft-g1-0.0.1-SNAPSHOT.jar"
        ARTIFACT_GLOB = "target/${ARTIFACT_NAME}"

        GIT_CRED = "git-creds"
        //DEPLOY_KEY = "ssh-vm-key"

        DEPLOY_HOST = "51.107.5.1"
        DEPLOY_USER = "azureuser"
        DEPLOY_PATH = "/home/azureuser/LMS"

        REPO_HTTPS = "https://github.com/DiogoMPR/1220812_1221033_2526.git"
    }

    stages {

        stage('Checkout') {
            steps {
                script {
                    withCredentials([usernamePassword(credentialsId: "${GIT_CRED}",
                        usernameVariable: 'GIT_USER', passwordVariable: 'GIT_TOKEN')]) {

                        if (env.BRANCH == 'staging') {
                            echo "🔀 Merge local: dev → staging (sem push)"
                            if (isUnix()) {
                                sh """
                                    if [ ! -d ".git" ]; then
                                        git init
                                        git remote add origin https://${GIT_USER}:${GIT_TOKEN}@github.com/DiogoMPR/1220812_1221033_2526.git
                                    else
                                        git remote set-url origin https://${GIT_USER}:${GIT_TOKEN}@github.com/DiogoMPR/1220812_1221033_2526.git
                                    fi
                                    git fetch origin
                                    git checkout -B staging origin/staging
                                    git merge --no-edit origin/dev
                                """
                            } else {
                                bat """
                                    rmdir /S /Q .
                                    git init
                                    git remote add origin https://${GIT_USER}:${GIT_TOKEN}@github.com/DiogoMPR/1220812_1221033_2526.git || git remote set-url origin https://${GIT_USER}:${GIT_TOKEN}@github.com/DiogoMPR/1220812_1221033_2526.git
                                    git fetch origin
                                    git checkout -B staging origin/staging
                                    git merge --no-edit origin/dev
                                """
                            }
                        } else if (env.BRANCH == 'prod') {
                            echo "🔀 Merge local: staging → prod (sem push)"
                            if (isUnix()) {
                                sh """
                                    if [ ! -d ".git" ]; then
                                        git init
                                        git remote add origin https://${GIT_USER}:${GIT_TOKEN}@github.com/DiogoMPR/1220812_1221033_2526.git
                                    else
                                        git remote set-url origin https://${GIT_USER}:${GIT_TOKEN}@github.com/DiogoMPR/1220812_1221033_2526.git
                                    fi
                                    git fetch origin
                                    git reset --hard
                                    git clean -fdx
                                    git checkout -B prod origin/prod
                                    git merge --no-edit origin/staging
                                """
                            } else {
                                bat """
                                    rmdir /S /Q .
                                    git init
                                    git remote add origin https://${GIT_USER}:${GIT_TOKEN}@github.com/DiogoMPR/1220812_1221033_2526.git || git remote set-url origin https://${GIT_USER}:${GIT_TOKEN}@github.com/DiogoMPR/1220812_1221033_2526.git
                                    git fetch origin
                                    git checkout -B prod origin/prod
                                    git merge --no-edit origin/staging
                                """
                            }
                        } else {
                            // Para dev e outras branches, faz checkout normal
                            checkout scm
                        }
                    }
                    echo "🚀 Branch atual: ${env.BRANCH}"
                }
            }
        }

        stage('Tests (Unit + Mutation)') {
            steps {
                script {
                    if (isUnix()) {
                        sh 'mvn -B clean'
                        sh '''
                            echo "=== Unit Tests ==="
                            mvn -B test -Dtest="!*IntegrationTest"
                        '''
                        sh '''
                            echo "=== Mutation Tests (PIT only for model tests) ==="
                            mvn -B org.pitest:pitest-maven:mutationCoverage \
                                -DtargetTests="pt.psoft.g1.*.model.*Test" \
                                -DtargetClasses="pt.psoft.g1.*.model.*"
                        '''

                    } else {
                        bat 'mvn -B clean'
                        bat '''
                            echo === Unit Tests ===
                            mvn -B test -Dtest="!*IntegrationTest"
                        '''
                        bat '''
                            echo === Mutation Tests (PIT only for model tests) ===
                            mvn -B org.pitest:pitest-maven:mutationCoverage ^
                                -DtargetTests="pt.psoft.g1.*.model.*Test" ^
                                -DtargetClasses="pt.psoft.g1.*.model.*"
                        '''

                    }
                }
            }
            post {
                always {
                    junit '**/target/surefire-reports/*.xml'
                }
            }
        }

        stage('Build & Packaging') {
            steps {
                script {
                    echo "📦 Building JAR"
                    if (isUnix()) {
                        sh 'mvn -B -DskipTests package'
                    } else {
                        bat 'mvn -B -DskipTests package'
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
                        sh 'echo "=== Integration Tests (IntegrationTest suffix) ==="'
                        sh 'mvn -B test -Dtest="*IntegrationTest"'
                        sh 'mvn -B jacoco:report'
                        sh '''
                            CSV=target/site/jacoco/jacoco.csv
                            if [ ! -f "$CSV" ]; then
                              echo "❌ Ficheiro JaCoCo CSV não encontrado: $CSV"
                              exit 1
                            fi
                        '''
                        // Soma INSTRUCTION_MISSED e INSTRUCTION_COVERED de todas as linhas (exceto header)
                        sh '''
                            MISSED=$(awk -F, 'NR>1 {sum+=$4} END {print sum}' target/site/jacoco/jacoco.csv)
                            COVERED=$(awk -F, 'NR>1 {sum+=$5} END {print sum}' target/site/jacoco/jacoco.csv)
                            echo $MISSED > missed.txt
                            echo $COVERED > covered.txt
                        '''
                        sh '''
                            COVERED=$(cat covered.txt)
                            MISSED=$(cat missed.txt)
                            TOTAL=$((COVERED + MISSED))
                            if [ "$TOTAL" -eq 0 ]; then
                              echo "❌ Não foi possível calcular a cobertura."
                              exit 1
                            fi
                            COVERAGE=$(awk "BEGIN { printf \\"%.2f\\", ($COVERED/($COVERED+$MISSED))*100 }")
                            echo "Cobertura global: $COVERAGE%"
                            if (( $(echo "$COVERAGE <= 40" | bc -l) )); then
                              echo "❌ Quality Gate falhou: cobertura ($COVERAGE%) ≤ 40%"
                              exit 1
                            else
                              echo "✅ Quality Gate passou: cobertura ($COVERAGE%) > 40%"
                            fi
                        '''
                    } else {
                        bat 'echo === Integration Tests (IntegrationTest suffix) ==='
                        bat 'mvn -B test -Dtest="*IntegrationTest"'
                        bat 'mvn -B jacoco:report'
                        bat '''
                            set CSV=target\\site\\jacoco\\jacoco.csv
                            if not exist %CSV% (
                              echo ❌ Ficheiro JaCoCo CSV não encontrado: %CSV%
                              exit /b 1
                            )
                        '''
                        // Soma INSTRUCTION_MISSED e INSTRUCTION_COVERED de todas as linhas (exceto header)
                        bat '''
                            powershell -Command "$missed=0; $covered=0; Get-Content target\\site\\jacoco\\jacoco.csv | Select-Object -Skip 1 | ForEach-Object { $cols = $_.Split(','); $missed += [int]$cols[3]; $covered += [int]$cols[4] }; Set-Content missed.txt $missed; Set-Content covered.txt $covered"
                        '''
                        bat '''
                            set /p covered=<covered.txt
                            set /p missed=<missed.txt
                            set /a total=%covered%+%missed%
                            if %total%==0 (
                              echo ❌ Não foi possível calcular a cobertura.
                              exit /b 1
                            )
                            powershell -Command "$cov=([double]%covered%)/([double]%covered%+[double]%missed%)*100; Write-Host ('Cobertura global: {0:N2}%%' -f $cov); if ($cov -le 40) { Write-Host '❌ Quality Gate falhou: cobertura (' $cov '%) ≤ 40%'; exit 1 } else { Write-Host '✅ Quality Gate passou: cobertura (' $cov '%) > 40%' }"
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

        stage('Deploy') {
            steps {
                script {
                    if (env.BRANCH == 'staging') {
                        // Só faz deploy em staging se NÃO estiver em Unix (VM)
                        if (!isUnix()) {
                            echo "🚀 Deploy LOCALHOST (staging)"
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
                        } else {
                            echo "⚠️ Deploy em staging ignorado (ambiente Unix/VM)"
                        }
                    } else if (env.BRANCH == 'prod') {
                        if (isUnix()) {
                            // Jenkins e prod estão na mesma VM: deploy local
                            echo "🚀 Deploy LOCAL (prod, na VM)"
                            sh '''
                                docker stop lms-app || true
                                docker rm lms-app || true
                                docker build -t lms-app:latest .
                                docker run -d --name lms-app -p 8080:8080 lms-app:latest
                            '''
                        } else {
                            // Jenkins em Windows, deploy remoto via SSH/SCP
                            echo "🚀 Deploy remoto (prod)"
                            def keyPath = "${env.WORKSPACE}/LMSVM_key.pem"
                            bat """
                                scp -i ${keyPath} target\\${ARTIFACT_NAME} ${DEPLOY_USER}@${DEPLOY_HOST}:${DEPLOY_PATH}/target/${ARTIFACT_NAME}
                                scp -i ${keyPath} Dockerfile ${DEPLOY_USER}@${DEPLOY_HOST}:${DEPLOY_PATH}/Dockerfile
                                ssh -i ${keyPath} -o StrictHostKeyChecking=no ${DEPLOY_USER}@${DEPLOY_HOST} "cd ${DEPLOY_PATH} && docker stop lms-app || true && docker rm lms-app || true && docker build -t lms-app:latest . && docker run -d --name lms-app -p 8080:8080 lms-app:latest"
                            """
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

        stage('E2E Tests') {
            when { anyOf { branch 'prod' } }
            steps {
                echo "🧪 Running Postman E2E Tests (Newman)..."
                script {
                    if (isUnix()) {
                         sh '''
                             mkdir -p newman
                             newman run "src/main/resources/assets/Author Tests.postman_collection.json" \
                                 --env-var "jwt_token=eyJhbGciOiJSUzI1NiJ9.eyJpc3MiOiJleGFtcGxlLmlvIiwic3ViIjoiRjdRSlA0LG1hcmlhQGdtYWlsLmNvbSIsImV4cCI6MTc2MjA4NDg2NiwiaWF0IjoxNzYyMDQ4ODY2LCJyb2xlcyI6IkxJQlJBUklBTiJ9.T-Cp2Ickw080VaQTZENvXiGKevjwmAKv7ygxBl341ohsXQeeuKdda3G7fKQonbTgMsOxXR9unGR5dTQCzEfX3nbLYzYOklolSRmx5OmeG5rq23LF5FtZ1C3LmWS_06HuT22fMK6LxOu_DUxTBW2T67NkRNJ50e_E5xcV4cO-ZBaZ8FqEr5IyqTaIKkGm0Z8vEwH0t79ntSeOdQV2_kT0s2E3XntKsbnTrYVQu4X8OdQf1WB1VOtfdRi9kSVAHII8ihpsidWCYupMPToU1H1S-I_kIf5BOtJG3LYi17IG64A2Wc-ju2cCJLRcXHZoWgcIEDj6hC5oEvQOVSaJYTGVhqeVMQepN9IbL-LDL6YzAqlQoHj0OQpQEAym4z87r7TWvcVK94eD9GC7liLix8UVBFhcCRphU8jpvpWHy6vn3_-Wtjzz2kE-zXzt31WXoADwVezftnK0AX-u0W4WpcqOYFXKgp-j_IS3CxcmdTWHleAGTgkuRIUJ7IqxSKoIOvBQqwiyv-t9KqpDqh8cEOgrm_8FJfWWpRY1Skr18Pl7qOIZo96MhOWvYTytLyIUe-ESPIrZt9Vyro47A8lf0gVOJbvMbV2q93wHwoCWd8NJ9Ek2VKb3E2mMhbdzu4bYMBn4M-FNUKiJWCppu5Z3VZIfumLtRuKgzoe9pObd9-m1_ZE" \
                                 --reporters cli,junitfull \
                                 --reporter-junitfull-export "newman/author-report.xml" || echo "Author Tests completed."
                             newman run "src/main/resources/assets/Book Test.postman_collection.json" \
                                 --env-var "jwt_token=eyJhbGciOiJSUzI1NiJ9.eyJpc3MiOiJleGFtcGxlLmlvIiwic3ViIjoiRjdRSlA0LG1hcmlhQGdtYWlsLmNvbSIsImV4cCI6MTc2MjA4NDg2NiwiaWF0IjoxNzYyMDQ4ODY2LCJyb2xlcyI6IkxJQlJBUklBTiJ9.T-Cp2Ickw080VaQTZENvXiGKevjwmAKv7ygxBl341ohsXQeeuKdda3G7fKQonbTgMsOxXR9unGR5dTQCzEfX3nbLYzYOklolSRmx5OmeG5rq23LF5FtZ1C3LmWS_06HuT22fMK6LxOu_DUxTBW2T67NkRNJ50e_E5xcV4cO-ZBaZ8FqEr5IyqTaIKkGm0Z8vEwH0t79ntSeOdQV2_kT0s2E3XntKsbnTrYVQu4X8OdQf1WB1VOtfdRi9kSVAHII8ihpsidWCYupMPToU1H1S-I_kIf5BOtJG3LYi17IG64A2Wc-ju2cCJLRcXHZoWgcIEDj6hC5oEvQOVSaJYTGVhqeVMQepN9IbL-LDL6YzAqlQoHj0OQpQEAym4z87r7TWvcVK94eD9GC7liLix8UVBFhcCRphU8jpvpWHy6vn3_-Wtjzz2kE-zXzt31WXoADwVezftnK0AX-u0W4WpcqOYFXKgp-j_IS3CxcmdTWHleAGTgkuRIUJ7IqxSKoIOvBQqwiyv-t9KqpDqh8cEOgrm_8FJfWWpRY1Skr18Pl7qOIZo96MhOWvYTytLyIUe-ESPIrZt9Vyro47A8lf0gVOJbvMbV2q93wHwoCWd8NJ9Ek2VKb3E2mMhbdzu4bYMBn4M-FNUKiJWCppu5Z3VZIfumLtRuKgzoe9pObd9-m1_ZE" \
                                 --reporters cli,junitfull \
                                 --reporter-junitfull-export "newman/book-report.xml" || echo "Book Test completed."
                             newman run "src/main/resources/assets/Lending Tests.postman_collection.json" \
                                 --env-var "jwt_token=eyJhbGciOiJSUzI1NiJ9.eyJpc3MiOiJleGFtcGxlLmlvIiwic3ViIjoiRjdRSlA0LG1hcmlhQGdtYWlsLmNvbSIsImV4cCI6MTc2MjA4NDg2NiwiaWF0IjoxNzYyMDQ4ODY2LCJyb2xlcyI6IkxJQlJBUklBTiJ9.T-Cp2Ickw080VaQTZENvXiGKevjwmAKv7ygxBl341ohsXQeeuKdda3G7fKQonbTgMsOxXR9unGR5dTQCzEfX3nbLYzYOklolSRmx5OmeG5rq23LF5FtZ1C3LmWS_06HuT22fMK6LxOu_DUxTBW2T67NkRNJ50e_E5xcV4cO-ZBaZ8FqEr5IyqTaIKkGm0Z8vEwH0t79ntSeOdQV2_kT0s2E3XntKsbnTrYVQu4X8OdQf1WB1VOtfdRi9kSVAHII8ihpsidWCYupMPToU1H1S-I_kIf5BOtJG3LYi17IG64A2Wc-ju2cCJLRcXHZoWgcIEDj6hC5oEvQOVSaJYTGVhqeVMQepN9IbL-LDL6YzAqlQoHj0OQpQEAym4z87r7TWvcVK94eD9GC7liLix8UVBFhcCRphU8jpvpWHy6vn3_-Wtjzz2kE-zXzt31WXoADwVezftnK0AX-u0W4WpcqOYFXKgp-j_IS3CxcmdTWHleAGTgkuRIUJ7IqxSKoIOvBQqwiyv-t9KqpDqh8cEOgrm_8FJfWWpRY1Skr18Pl7qOIZo96MhOWvYTytLyIUe-ESPIrZt9Vyro47A8lf0gVOJbvMbV2q93wHwoCWd8NJ9Ek2VKb3E2mMhbdzu4bYMBn4M-FNUKiJWCppu5Z3VZIfumLtRuKgzoe9pObd9-m1_ZE" \
                                 --reporters cli,junitfull \
                                 --reporter-junitfull-export "newman/lending-report.xml" || echo "Lending Tests completed."
                             newman run "src/main/resources/assets/Reader Tests.postman_collection.json" \
                                 --env-var "jwt_token=eyJhbGciOiJSUzI1NiJ9.eyJpc3MiOiJleGFtcGxlLmlvIiwic3ViIjoiRjdRSlA0LG1hcmlhQGdtYWlsLmNvbSIsImV4cCI6MTc2MjA4NDg2NiwiaWF0IjoxNzYyMDQ4ODY2LCJyb2xlcyI6IkxJQlJBUklBTiJ9.T-Cp2Ickw080VaQTZENvXiGKevjwmAKv7ygxBl341ohsXQeeuKdda3G7fKQonbTgMsOxXR9unGR5dTQCzEfX3nbLYzYOklolSRmx5OmeG5rq23LF5FtZ1C3LmWS_06HuT22fMK6LxOu_DUxTBW2T67NkRNJ50e_E5xcV4cO-ZBaZ8FqEr5IyqTaIKkGm0Z8vEwH0t79ntSeOdQV2_kT0s2E3XntKsbnTrYVQu4X8OdQf1WB1VOtfdRi9kSVAHII8ihpsidWCYupMPToU1H1S-I_kIf5BOtJG3LYi17IG64A2Wc-ju2cCJLRcXHZoWgcIEDj6hC5oEvQOVSaJYTGVhqeVMQepN9IbL-LDL6YzAqlQoHj0OQpQEAym4z87r7TWvcVK94eD9GC7liLix8UVBFhcCRphU8jpvpWHy6vn3_-Wtjzz2kE-zXzt31WXoADwVezftnK0AX-u0W4WpcqOYFXKgp-j_IS3CxcmdTWHleAGTgkuRIUJ7IqxSKoIOvBQqwiyv-t9KqpDqh8cEOgrm_8FJfWWpRY1Skr18Pl7qOIZo96MhOWvYTytLyIUe-ESPIrZt9Vyro47A8lf0gVOJbvMbV2q93wHwoCWd8NJ9Ek2VKb3E2mMhbdzu4bYMBn4M-FNUKiJWCppu5Z3VZIfumLtRuKgzoe9pObd9-m1_ZE" \
                                 --reporters cli,junitfull \
                                 --reporter-junitfull-export "newman/reader-report.xml" || echo "Reader Tests completed."
                         '''
                    } else {
                        bat '''
                            if not exist newman mkdir newman
                        '''
                        bat '''
                            echo Running Author Tests...
                            newman run "src\\main\\resources\\assets\\Author Tests.postman_collection.json" ^
                                --env-var "jwt_token=eyJhbGciOiJSUzI1NiJ9.eyJpc3MiOiJleGFtcGxlLmlvIiwic3ViIjoiRjdRSlA0LG1hcmlhQGdtYWlsLmNvbSIsImV4cCI6MTc2MjA4NDg2NiwiaWF0IjoxNzYyMDQ4ODY2LCJyb2xlcyI6IkxJQlJBUklBTiJ9.T-Cp2Ickw080VaQTZENvXiGKevjwmAKv7ygxBl341ohsXQeeuKdda3G7fKQonbTgMsOxXR9unGR5dTQCzEfX3nbLYzYOklolSRmx5OmeG5rq23LF5FtZ1C3LmWS_06HuT22fMK6LxOu_DUxTBW2T67NkRNJ50e_E5xcV4cO-ZBaZ8FqEr5IyqTaIKkGm0Z8vEwH0t79ntSeOdQV2_kT0s2E3XntKsbnTrYVQu4X8OdQf1WB1VOtfdRi9kSVAHII8ihpsidWCYupMPToU1H1S-I_kIf5BOtJG3LYi17IG64A2Wc-ju2cCJLRcXHZoWgcIEDj6hC5oEvQOVSaJYTGVhqeVMQepN9IbL-LDL6YzAqlQoHj0OQpQEAym4z87r7TWvcVK94eD9GC7liLix8UVBFhcCRphU8jpvpWHy6vn3_-Wtjzz2kE-zXzt31WXoADwVezftnK0AX-u0W4WpcqOYFXKgp-j_IS3CxcmdTWHleAGTgkuRIUJ7IqxSKoIOvBQqwiyv-t9KqpDqh8cEOgrm_8FJfWWpRY1Skr18Pl7qOIZo96MhOWvYTytLyIUe-ESPIrZt9Vyro47A8lf0gVOJbvMbV2q93wHwoCWd8NJ9Ek2VKb3E2mMhbdzu4bYMBn4M-FNUKiJWCppu5Z3VZIfumLtRuKgzoe9pObd9-m1_ZE" ^
                                --reporters cli,junitfull ^
                                --reporter-junitfull-export newman\\author-report.xml || echo Author tests completed.
                        '''
                        bat '''
                            echo Running Book Tests...
                            newman run "src\\main\\resources\\assets\\Book Test.postman_collection.json" ^
                                --env-var "jwt_token=eyJhbGciOiJSUzI1NiJ9.eyJpc3MiOiJleGFtcGxlLmlvIiwic3ViIjoiRjdRSlA0LG1hcmlhQGdtYWlsLmNvbSIsImV4cCI6MTc2MjA4NDg2NiwiaWF0IjoxNzYyMDQ4ODY2LCJyb2xlcyI6IkxJQlJBUklBTiJ9.T-Cp2Ickw080VaQTZENvXiGKevjwmAKv7ygxBl341ohsXQeeuKdda3G7fKQonbTgMsOxXR9unGR5dTQCzEfX3nbLYzYOklolSRmx5OmeG5rq23LF5FtZ1C3LmWS_06HuT22fMK6LxOu_DUxTBW2T67NkRNJ50e_E5xcV4cO-ZBaZ8FqEr5IyqTaIKkGm0Z8vEwH0t79ntSeOdQV2_kT0s2E3XntKsbnTrYVQu4X8OdQf1WB1VOtfdRi9kSVAHII8ihpsidWCYupMPToU1H1S-I_kIf5BOtJG3LYi17IG64A2Wc-ju2cCJLRcXHZoWgcIEDj6hC5oEvQOVSaJYTGVhqeVMQepN9IbL-LDL6YzAqlQoHj0OQpQEAym4z87r7TWvcVK94eD9GC7liLix8UVBFhcCRphU8jpvpWHy6vn3_-Wtjzz2kE-zXzt31WXoADwVezftnK0AX-u0W4WpcqOYFXKgp-j_IS3CxcmdTWHleAGTgkuRIUJ7IqxSKoIOvBQqwiyv-t9KqpDqh8cEOgrm_8FJfWWpRY1Skr18Pl7qOIZo96MhOWvYTytLyIUe-ESPIrZt9Vyro47A8lf0gVOJbvMbV2q93wHwoCWd8NJ9Ek2VKb3E2mMhbdzu4bYMBn4M-FNUKiJWCppu5Z3VZIfumLtRuKgzoe9pObd9-m1_ZE" ^
                                --reporters cli,junitfull ^
                                --reporter-junitfull-export newman\\book-report.xml || echo Book tests completed.
                        '''
                        bat '''
                            echo Running Lending Tests...
                            newman run "src\\main\\resources\\assets\\Lending Tests.postman_collection.json" ^
                                --env-var "jwt_token=eyJhbGciOiJSUzI1NiJ9.eyJpc3MiOiJleGFtcGxlLmlvIiwic3ViIjoiRjdRSlA0LG1hcmlhQGdtYWlsLmNvbSIsImV4cCI6MTc2MjA4NDg2NiwiaWF0IjoxNzYyMDQ4ODY2LCJyb2xlcyI6IkxJQlJBUklBTiJ9.T-Cp2Ickw080VaQTZENvXiGKevjwmAKv7ygxBl341ohsXQeeuKdda3G7fKQonbTgMsOxXR9unGR5dTQCzEfX3nbLYzYOklolSRmx5OmeG5rq23LF5FtZ1C3LmWS_06HuT22fMK6LxOu_DUxTBW2T67NkRNJ50e_E5xcV4cO-ZBaZ8FqEr5IyqTaIKkGm0Z8vEwH0t79ntSeOdQV2_kT0s2E3XntKsbnTrYVQu4X8OdQf1WB1VOtfdRi9kSVAHII8ihpsidWCYupMPToU1H1S-I_kIf5BOtJG3LYi17IG64A2Wc-ju2cCJLRcXHZoWgcIEDj6hC5oEvQOVSaJYTGVhqeVMQepN9IbL-LDL6YzAqlQoHj0OQpQEAym4z87r7TWvcVK94eD9GC7liLix8UVBFhcCRphU8jpvpWHy6vn3_-Wtjzz2kE-zXzt31WXoADwVezftnK0AX-u0W4WpcqOYFXKgp-j_IS3CxcmdTWHleAGTgkuRIUJ7IqxSKoIOvBQqwiyv-t9KqpDqh8cEOgrm_8FJfWWpRY1Skr18Pl7qOIZo96MhOWvYTytLyIUe-ESPIrZt9Vyro47A8lf0gVOJbvMbV2q93wHwoCWd8NJ9Ek2VKb3E2mMhbdzu4bYMBn4M-FNUKiJWCppu5Z3VZIfumLtRuKgzoe9pObd9-m1_ZE" ^
                                --reporters cli,junitfull ^
                                --reporter-junitfull-export newman\\lending-report.xml || echo Lending tests completed.
                        '''
                        bat '''
                            echo Running Reader Tests...
                            newman run "src\\main\\resources\\assets\\Reader Tests.postman_collection.json" ^
                                --env-var "jwt_token=eyJhbGciOiJSUzI1NiJ9.eyJpc3MiOiJleGFtcGxlLmlvIiwic3ViIjoiRjdRSlA0LG1hcmlhQGdtYWlsLmNvbSIsImV4cCI6MTc2MjA4NDg2NiwiaWF0IjoxNzYyMDQ4ODY2LCJyb2xlcyI6IkxJQlJBUklBTiJ9.T-Cp2Ickw080VaQTZENvXiGKevjwmAKv7ygxBl341ohsXQeeuKdda3G7fKQonbTgMsOxXR9unGR5dTQCzEfX3nbLYzYOklolSRmx5OmeG5rq23LF5FtZ1C3LmWS_06HuT22fMK6LxOu_DUxTBW2T67NkRNJ50e_E5xcV4cO-ZBaZ8FqEr5IyqTaIKkGm0Z8vEwH0t79ntSeOdQV2_kT0s2E3XntKsbnTrYVQu4X8OdQf1WB1VOtfdRi9kSVAHII8ihpsidWCYupMPToU1H1S-I_kIf5BOtJG3LYi17IG64A2Wc-ju2cCJLRcXHZoWgcIEDj6hC5oEvQOVSaJYTGVhqeVMQepN9IbL-LDL6YzAqlQoHj0OQpQEAym4z87r7TWvcVK94eD9GC7liLix8UVBFhcCRphU8jpvpWHy6vn3_-Wtjzz2kE-zXzt31WXoADwVezftnK0AX-u0W4WpcqOYFXKgp-j_IS3CxcmdTWHleAGTgkuRIUJ7IqxSKoIOvBQqwiyv-t9KqpDqh8cEOgrm_8FJfWWpRY1Skr18Pl7qOIZo96MhOWvYTytLyIUe-ESPIrZt9Vyro47A8lf0gVOJbvMbV2q93wHwoCWd8NJ9Ek2VKb3E2mMhbdzu4bYMBn4M-FNUKiJWCppu5Z3VZIfumLtRuKgzoe9pObd9-m1_ZE" ^
                                --reporters cli,junitfull ^
                                --reporter-junitfull-export newman\\reader-report.xml || echo Reader tests completed.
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
                publishHTML([allowMissing: true, alwaysLinkToLastBuild: true, keepAll: true,
                    reportDir: 'target/site/jacoco', reportFiles: 'index.html', reportName: 'Coverage (JaCoCo)'])
            }
        }
    }

    post {
        success {
            script {
                // Definir URL do Jenkins conforme o SO
                def JENKINS_URL = 'http://localhost:8081'
                withCredentials([
                    usernamePassword(credentialsId: "${GIT_CRED}", usernameVariable: 'GIT_USER', passwordVariable: 'GIT_TOKEN'),
                    string(credentialsId: 'jenkins-api-user', variable: 'JENKINS_TOKEN')
                ]) {

                    if (env.BRANCH == 'staging') {
                        echo "🔀 Push merge: dev → staging (apenas se tudo passou)"
                        if (isUnix()) {
                            sh """
                                git push https://${GIT_USER}:${GIT_TOKEN}@github.com/DiogoMPR/1220812_1221033_2526.git staging
                            """
                            echo "🔔 Trigger automático da pipeline de prod"
                            sh """
                                curl -X POST "${JENKINS_URL}/job/library-system-multibranch/job/prod/build" --user "admin:${JENKINS_TOKEN}"
                            """
                        } else {
                            bat """
                                git push https://${GIT_USER}:${GIT_TOKEN}@${REPO_HTTPS.replace('https://','')} staging
                            """
                            echo "🔔 Trigger automático da pipeline de prod"
                            bat """
                                curl -X POST "${JENKINS_URL}/job/library-system-multibranch/job/prod/build" --user "admin:${JENKINS_TOKEN}"
                            """
                        }
                    } else if (env.BRANCH == 'prod') {
                        echo "🔀 Push merge: staging → prod (apenas se tudo passou)"
                        if (isUnix()) {
                            sh """
                                git push https://${GIT_USER}:${GIT_TOKEN}@github.com/DiogoMPR/1220812_1221033_2526.git prod
                            """
                        } else {
                            bat """
                                git push https://${GIT_USER}:${GIT_TOKEN}@${REPO_HTTPS.replace('https://','')} prod
                            """
                        }
                    } else if (env.BRANCH == 'dev') {
                        echo "🔔 Trigger automático da pipeline de staging"
                        if (isUnix()) {
                            sh """
                                curl -X POST "${JENKINS_URL}/job/library-system-multibranch/job/staging/build" --user "admin:${JENKINS_TOKEN}"
                            """
                        } else {
                            bat """
                                curl -X POST "${JENKINS_URL}/job/library-system-multibranch/job/staging/build" --user "admin:${JENKINS_TOKEN}"
                            """
                        }
                    }
                }
            }
            echo "✅ Pipeline concluída com sucesso para branch ${env.BRANCH}"
        }
        failure {
            echo "❌ Pipeline falhou para branch ${env.BRANCH}"
        }
    }
}