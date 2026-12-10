// =====================================================================
//  Pipeline CI/CD de l'architecture microservices
//  Reutilise le Jenkins et le SonarQube du projet DevOps.
// =====================================================================
pipeline {
    agent any

    options {
        timestamps()
        skipDefaultCheckout()               // evite un 2e checkout automatique (on le fait dans l'etape CHECKOUT)
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    triggers {
        pollSCM('H/2 * * * *')              // verifie GitHub toutes les 2 minutes
    }

    parameters {
        booleanParam(name: 'PUSH_IMAGES', defaultValue: false,
                     description: 'Publier les 6 images sur Docker Hub (long : a cocher pour une livraison)')
    }

    environment {
        // Les 6 modules a construire en images Docker
        SERVICES = 'config-server eureka-server student-service enrollment-service department-service api-gateway'
    }

    stages {
        stage('CHECKOUT') {
            steps {
                checkout scm
            }
        }

        stage('BUILD & TESTS') {
            steps {
                // Le pom parent construit les 6 modules ; JaCoCo mesure la couverture des tests
                sh 'mvn -B clean verify'
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: '**/target/surefire-reports/*.xml'
                }
            }
        }

        stage('SONARQUBE') {
            steps {
                withSonarQubeEnv('sonarqube') {
                    sh '''mvn -B org.sonarsource.scanner.maven:sonar-maven-plugin:5.1.0.4751:sonar \
                          -Dsonar.projectKey=microservices-student \
                          -Dsonar.projectName="Microservices Student Management"'''
                }
            }
        }

        stage('QUALITY GATE') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('DOCKER BUILD') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub-cred',
                        usernameVariable: 'DOCKER_USER', passwordVariable: 'DOCKER_PASS')]) {
                    sh '''
                        for svc in $SERVICES; do
                          echo "=== Image $svc ==="
                          docker build -t $DOCKER_USER/ms-$svc:$BUILD_NUMBER -t $DOCKER_USER/ms-$svc:latest ./$svc
                        done
                    '''
                }
            }
        }

        stage('DOCKER PUSH') {
            when { expression { return params.PUSH_IMAGES } }
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub-cred',
                        usernameVariable: 'DOCKER_USER', passwordVariable: 'DOCKER_PASS')]) {
                    sh 'echo "$DOCKER_PASS" | docker login -u "$DOCKER_USER" --password-stdin'
                    script {
                        env.SERVICES.split(' ').each { svc ->
                            retry(3) { sh "docker push \$DOCKER_USER/ms-${svc}:\$BUILD_NUMBER" }
                            retry(3) { sh "docker push \$DOCKER_USER/ms-${svc}:latest" }
                        }
                    }
                    sh 'docker logout'
                }
            }
        }
    }

    post {
        always {
            emailext(
                to: '$DEFAULT_RECIPIENTS',
                subject: "[Jenkins] ${env.JOB_NAME} #${env.BUILD_NUMBER} : ${currentBuild.currentResult}",
                mimeType: 'text/html',
                body: """<h2>Build ${env.JOB_NAME} #${env.BUILD_NUMBER}</h2>
                         <p>Resultat : ${currentBuild.currentResult}</p>
                         <p>Duree : ${currentBuild.durationString}</p>
                         <p>Images publiees sur Docker Hub : ${params.PUSH_IMAGES ? 'oui' : 'non'}</p>
                         <a href="${env.BUILD_URL}">Voir le build dans Jenkins</a>""",
                attachLog: currentBuild.currentResult != 'SUCCESS'
            )
        }
    }
}
