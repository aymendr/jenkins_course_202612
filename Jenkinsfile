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
