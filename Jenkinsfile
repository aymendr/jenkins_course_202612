pipeline {
  agent any
  tools {
      maven 'maven3'
  }
  options {
    timestamps()
    buildDiscarder(logRotator(numToKeepStr: '10'))
  }

  stages {
    stage('Build & Test') {
      steps {
        sh 'mvn -B clean test'
      }
    }

    stage('Package JAR') {
      steps {
        sh 'mvn -B package -DskipTests'
        archiveArtifacts artifacts: 'target/*.jar', fingerprint: true
      }
    }
  }

  post {
    always {
      junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
    }
    success {
      echo "Build Spring Boot réussi : JAR généré dans target/."
    }
    failure {
      echo "Échec du build Spring Boot : vérifiez les logs Maven ou les rapports JUnit."
    }
  }
}
