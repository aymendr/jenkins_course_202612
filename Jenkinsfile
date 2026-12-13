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
  }

  post {
    success {
      echo "Pipeline Spring Boot réussi : tests, rapports qualité/couverture et JAR généré dans target/."
    }
    failure {
      echo "Échec du pipeline Spring Boot : vérifiez Surefire, JaCoCo, l'analyse statique ou les logs Maven."
    }
  }
}
