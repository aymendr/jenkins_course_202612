pipeline {
  agent any
  //  any
    //label 'docker-agent-1'
  //}
  tools {
    maven 'maven3'
  }
  options {
    timestamps()
    buildDiscarder(logRotator(numToKeepStr: '10'))
  }

  stages {
  stage('SonarQube Analysis') {
      steps {
        withSonarQubeEnv('sonarqube') {
          sh 'mvn org.sonarsource.scanner.maven:sonar-maven-plugin:sonar \
              -Dsonar.projectKey=jenkins_course_202612 \
              -Dsonar.host.url="$SONAR_HOST_URL" \
              -Dsonar.token="$SONAR_TOKEN"'
          //sh 'mvn sonar:sonar -Dsonar.projectKey=jenkins_course_202612'
        }
      }
    }    
    stage('Build, Test & Couverture') {
      steps {
        sh 'mvn -B clean test jacoco:report'
      }
      post {
        always {
          junit allowEmptyResults: false, testResults: 'target/surefire-reports/TEST-*.xml'
          archiveArtifacts artifacts: 'target/site/jacoco/**', allowEmptyArchive: true
        }
      }
    }
    stage('Analyse Qualite (Checkstyle, PMD, SpotBugs)') {
      steps {
        sh 'mvn -B checkstyle:check pmd:check pmd:cpd-check spotbugs:check'
      }
    }
    stage('SonarQube Analysis') {
      steps {
        withSonarQubeEnv('sonarqube') {
          sh 'mvn org.sonarsource.scanner.maven:sonar-maven-plugin:sonar \
  -Dsonar.projectKey=jenkins_course_202612 \
  -Dsonar.host.url="$SONAR_HOST_URL" \
  -Dsonar.token="$SONAR_TOKEN"'
          //sh 'mvn sonar:sonar -Dsonar.projectKey=jenkins_course_202612'
        }
      }
    }


    stage('Controle Couverture JaCoCo') {
      steps {
        sh 'mvn -B jacoco:check'
      }
    }
    

    stage('Package JAR') {
      steps {
        sh 'mvn -B package -DskipTests'
        archiveArtifacts artifacts: 'target/*.jar', fingerprint: true
      }
    }
    stage('Deploy JAR') {
        steps {
          sh '''
            set -e
            DEPLOY_DIR="/home/jenkins/deployments/webapp"
            mkdir -p "$DEPLOY_DIR"
            cp target/*.jar "$DEPLOY_DIR/webapp-${BUILD_NUMBER}.jar"
            ln -sfn "$DEPLOY_DIR/webapp-${BUILD_NUMBER}.jar" "$DEPLOY_DIR/webapp-current.jar"

            PIDS=$(ps -eo pid,args | grep "[w]ebapp-current.jar" | awk '{print $1}' || true)
            if [ -n "$PIDS" ]; then
              kill $PIDS || true
              sleep 2
            fi

            JENKINS_NODE_COOKIE=dontKillMe HUDSON_SERVER_COOKIE=dontKillMe \
            nohup java -jar "$DEPLOY_DIR/webapp-current.jar" > "$DEPLOY_DIR/webapp.log" 2>&1 < /dev/null &
            sleep 5

            ps -eo pid,args | grep "[w]ebapp-current.jar"
            tail -n 20 "$DEPLOY_DIR/webapp.log" || true
          '''
        }
    }    

  }

  

  post {
    success {
      echo "Pipeline Spring Boot réussi : JAR généré dans target/."
      mail(
        to: 'driraaymen@gmail.com',
        subject: "[Jenkins OK] ${env.JOB_NAME} #${env.BUILD_NUMBER}",
        body: """Le build #${env.BUILD_NUMBER} de ${env.JOB_NAME} a réussi.
  Détails : ${env.BUILD_URL}"""
      )
    }
    failure {
      echo "Échec du pipeline Spring Boot : vérifiez les logs Maven ou les rapports JUnit."
      mail(
        to: 'driraaymen@gmail.com',
        subject: "[Jenkins KO] ${env.JOB_NAME} #${env.BUILD_NUMBER}",
        body: """Le build #${env.BUILD_NUMBER} de ${env.JOB_NAME} a échoué.
  Vérifiez les logs et rapports JUnit/JaCoCo : ${env.BUILD_URL}"""
      )
    }
  }
}
