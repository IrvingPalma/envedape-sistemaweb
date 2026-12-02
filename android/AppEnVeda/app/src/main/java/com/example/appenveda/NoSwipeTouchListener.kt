import android.content.Context
import android.view.MotionEvent
import androidx.recyclerview.widget.RecyclerView

class NoSwipeTouchListener(context: Context) : RecyclerView.OnItemTouchListener {
    override fun onInterceptTouchEvent(rv: RecyclerView, e: MotionEvent): Boolean {
        return e.action == MotionEvent.ACTION_MOVE && Math.abs(e.x - e.rawX) > Math.abs(e.y - e.rawY)
    }

    override fun onTouchEvent(rv: RecyclerView, e: MotionEvent) {
        // No hacer nada
    }

    override fun onRequestDisallowInterceptTouchEvent(disallowIntercept: Boolean) {
        // No hacer nada
    }
}
