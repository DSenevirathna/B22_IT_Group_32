
def tagsForBranch(String branch) {
    def modules = ['reg', 'cm', 'pm', 'sm', 'um', 'cp']
    def code = branch.startsWith('feature/') ? branch.substring('feature/'.length()) : ''
    if (modules.contains(code)) return "@${code} and not @known-bug"
    if (branch == 'main') return 'not @known-bug'
    return '@smoke'
}

pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
        timeout(time: 60, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '5'))
    }

    parameters {
        string(name: 'TAGS', defaultValue: '',
               description: 'Cucumber tags to run, for example @smoke. Leave empty to use the default of the branch.')
    }

    stages {
        stage('Check QA app') {
            steps {
                bat 'curl.exe -fsS --max-time 10 http://localhost:8080/api/health'
            }
        }

        stage('Run tests') {
            steps {
                script {
                    // a pull request build has the name PR-<number>, so use its source branch
                    def branch = env.CHANGE_BRANCH ?: env.BRANCH_NAME ?: ''
                    def tags = params.TAGS?.trim() ?: tagsForBranch(branch)
                    if (!(tags ==~ /[@\w\- ()]+/)) error "Invalid tags: ${tags}"
                    currentBuild.description = tags
                    bat "mvn -B clean test \"-Dcucumber.filter.tags=${tags}\""
                }
            }
        }
    }

        post {
        always {
            junit testResults: 'target/surefire-reports/TEST-*.xml', allowEmptyResults: true
            archiveArtifacts artifacts: 'target/cucumber-report.html, target/allure-results/**', allowEmptyArchive: true
            allure commandline: 'allure', includeProperties: false, results: [[path: 'target/allure-results']]
        }
    }
}
