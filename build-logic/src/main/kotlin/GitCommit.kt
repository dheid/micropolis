import java.io.File
import java.io.Serializable
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import org.eclipse.jgit.storage.file.FileRepositoryBuilder
import org.gradle.api.Project
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.Provider
import org.gradle.api.provider.ValueSource
import org.gradle.api.provider.ValueSourceParameters

/** The commit that is built: full hash and commit time in the format of git-commit-id. */
data class GitCommit(val revision: String, val time: String) : Serializable {
  val abbreviation
    get() = if (revision.length == 40) revision.take(7) else revision
}

/** Reads HEAD with JGit, so that no git binary is needed; absent without a repository. */
abstract class GitHead : ValueSource<GitCommit, GitHead.Parameters> {
  interface Parameters : ValueSourceParameters {
    val directory: DirectoryProperty
  }

  override fun obtain(): GitCommit? {
    val builder = FileRepositoryBuilder().findGitDir(parameters.directory.get().asFile)
    if (builder.gitDir == null) return null
    builder.build().use { repository ->
      val head = repository.resolve("HEAD") ?: return null
      val commit = repository.parseCommit(head)
      return GitCommit(head.name, format(commit.commitTime.toLong()))
    }
  }

  private fun format(seconds: Long) =
    DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX")
      .format(Instant.ofEpochSecond(seconds).atZone(ZoneId.systemDefault()))
}

/**
 * The commit of the checkout. A source package without repository, like the AUR one, passes it with
 * -PscmRevision=<hash> and -PbuildTime=<time>.
 */
fun Project.gitCommit(): Provider<GitCommit> {
  val given = providers.gradleProperty("scmRevision")
  val head =
    providers.of(GitHead::class.java) {
      parameters.directory.set(isolated.rootProject.projectDirectory)
    }
  val time = providers.gradleProperty("buildTime").orElse("")
  return given.zip(time) { revision, at -> GitCommit(revision, at) }.orElse(head)
}
