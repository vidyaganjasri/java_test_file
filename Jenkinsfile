pipeline {
    agent any

    triggers {
        issueCommentTrigger('.*rerun this build.*')
    }

    stages {

        stage('Build & Dependency Compatibility Tests') {
            steps {
                echo '[GUARDIAN] Running Maven dependency compatibility tests...'
                sh 'mvn test -Dtest=DependencyCompatibilityTest -q'
            }
        }

    }

    post {
        success {
            echo '[GUARDIAN] ✅ Build PASSED — safe to merge PR'
        }
        failure {
            echo '[GUARDIAN] ❌ Build FAILED — RAG will suggest fix'
        }
    }
}
