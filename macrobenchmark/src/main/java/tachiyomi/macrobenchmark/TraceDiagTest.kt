package tachiyomi.macrobenchmark

import androidx.benchmark.runServer
import androidx.benchmark.traceprocessor.ExperimentalTraceProcessorApi
import androidx.benchmark.traceprocessor.PerfettoTrace
import androidx.benchmark.traceprocessor.TraceProcessor
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Test

@OptIn(ExperimentalTraceProcessorApi::class)
class TraceDiagTest {
    @Test
    fun diagnoseTrace() {
        val args = InstrumentationRegistry.getArguments()
        val path = args.getString("diagTrace")
            ?: "/storage/emulated/0/Android/media/tachiyomi.macrobenchmark/diag.perfetto-trace"
        val report = StringBuilder()
        TraceProcessor.runServer<Unit> {
            loadTrace<Unit>(PerfettoTrace(path)) {
                report.appendLine("=== diag $path")
                report.appendLine("stats:")
                query("SELECT name, value FROM stats WHERE name LIKE '%version%' OR name LIKE '%trace%' LIMIT 20")
                    .forEach { report.appendLine("  $it") }
                report.appendLine("process count:")
                query("SELECT count(*) as c FROM process")
                    .forEach { report.appendLine("  $it") }
                report.appendLine("draw:")
                query("SELECT p.name as pname, count(*) as c FROM slice s JOIN thread_track tt ON tt.id=s.track_id JOIN thread th USING(utid) JOIN process p USING(upid) WHERE s.name LIKE 'DrawFrame%' GROUP BY p.name")
                    .forEach { report.appendLine("  $it") }
                report.appendLine("choreo:")
                query("SELECT p.name as pname, count(*) as c FROM slice s JOIN thread_track tt ON tt.id=s.track_id JOIN thread th USING(utid) JOIN process p USING(upid) WHERE s.name LIKE 'Choreographer#doFrame%' GROUP BY p.name")
                    .forEach { report.appendLine("  $it") }
                report.appendLine("timeline:")
                query("SELECT count(*) as c FROM actual_frame_timeline_slice")
                    .forEach { report.appendLine("  $it") }
                val pkg = "com.dark.animetailv2.benchmark"
                val filter = "(process.name LIKE \"$pkg\" OR process.name LIKE \"$pkg:%\" OR process.name LIKE \"${pkg.takeLast(15)}\")"
                val fullSql = """
                    SELECT slice.name as name, slice.ts as ts, slice.dur as dur
                    FROM slice
                        INNER JOIN thread_track on slice.track_id = thread_track.id
                        INNER JOIN thread USING(utid)
                        INNER JOIN process USING(upid)
                    WHERE (
                        ( slice.name LIKE 'Choreographer#doFrame%'
                            AND slice.name NOT LIKE 'Choreographer#doFrame - resynced to%'
                            AND process.pid LIKE thread.tid
                        ) OR
                        ( slice.name LIKE 'DrawFrame%' AND thread.name = 'RenderThread' )
                    ) AND $filter
                    UNION
                    SELECT
                        'actual ' || actual_frame_timeline_slice.name as name,
                        actual_frame_timeline_slice.ts as ts,
                        actual_frame_timeline_slice.dur as dur
                    FROM actual_frame_timeline_slice
                        INNER JOIN process USING(upid)
                    WHERE
                        $filter
                    UNION
                    SELECT
                        'expected ' || expected_frame_timeline_slice.name as name,
                        expected_frame_timeline_slice.ts as ts,
                        expected_frame_timeline_slice.dur as dur
                    FROM expected_frame_timeline_slice
                        INNER JOIN process USING(upid)
                    WHERE
                        $filter
                    ORDER BY ts ASC
                """.trimIndent()
                report.appendLine("filter: $filter")
                report.appendLine("full query count:")
                query("SELECT count(*) as c FROM ($fullSql)")
                    .forEach { report.appendLine("  $it") }
                report.appendLine("full query groups:")
                query("SELECT name, count(*) as c FROM ($fullSql) GROUP BY name")
                    .forEach { report.appendLine("  $it") }
            }
        }
        throw AssertionError(report.toString())
    }
}
