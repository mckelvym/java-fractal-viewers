package fractal.plugin;

import org.eclipse.core.runtime.jobs.IJobChangeEvent;
import org.eclipse.core.runtime.jobs.IJobChangeListener;
import org.eclipse.core.runtime.jobs.Job;
import org.eclipse.core.runtime.jobs.JobChangeAdapter;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.MouseAdapter;
import org.eclipse.swt.events.MouseEvent;
import org.eclipse.swt.events.PaintEvent;
import org.eclipse.swt.events.PaintListener;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.ImageData;
import org.eclipse.swt.graphics.PaletteData;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Canvas;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Event;
import org.eclipse.swt.widgets.Listener;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.part.ViewPart;

import fractal.util.MandelbrotJob;

public class View extends ViewPart
{

	public static final String		ID	= "fractal.plugin.view";

	protected Canvas				m_Canvas;

	protected Boolean				m_IsDrawn;
	protected IJobChangeListener	m_UpdateCanvasListener;
	protected Integer[][]			m_CanvasBuffer;
	

	public View()
	{
		m_IsDrawn = false;
		m_UpdateCanvasListener = new JobChangeAdapter()
		{

			@Override
			public void done(final IJobChangeEvent event)
			{
				PlatformUI.getWorkbench().getDisplay().asyncExec(new Runnable()
				{
					@Override
					public void run()
					{
						final Point size = getBufferSize();
						final ImageData id = new ImageData(size.x, size.y, 24,
								new PaletteData(0xFF0000, 0x00FF00, 0x0000FF));
						for (int x = 0; x < size.x; x++)
						{
							for (int y = 0; y < size.y; y++)
							{
								id.setPixel(x, y, m_CanvasBuffer[x][y]);
							}
						}
						drawImageData(id);
					}
				});
			}
		};
		m_CanvasBuffer = new Integer[0][0];
		m_Zoom = 0.005;
		m_ZoomInc = m_Zoom;
	}

	/**
	 * This is a callback that will allow us to create the viewer and initialize
	 * it.
	 */
	@Override
	public void createPartControl(final Composite p_Parent)
	{
		p_Parent.setLayout(new GridLayout(1, false));
		m_Canvas = new Canvas(p_Parent, SWT.NONE);
		m_Canvas.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true, 1,
				1));
		m_Canvas.addListener(SWT.Resize, new Listener()
		{

			@Override
			public void handleEvent(Event event)
			{
				calculateAndDraw();
			}
		});
		m_Canvas.addPaintListener(new PaintListener()
		{
			@Override
			public void paintControl(PaintEvent e)
			{
				calculateAndDraw();
			}
		});
		m_Canvas.addMouseListener(new MouseAdapter()
		{

			@Override
			public void mouseDown(MouseEvent e)
			{
				if (m_Zoom <= m_ZoomInc)
					m_ZoomInc = m_Zoom * 0.1;
				m_Zoom -= m_ZoomInc;

				System.out.println(m_Zoom + " " + m_ZoomInc);
				calculateAndDraw();
			}
		});
	}

	protected Double	m_ZoomInc;
	protected Double	m_Zoom;

	protected void calculateAndDraw()
	{
		final Point size = getBufferSize();
		m_CanvasBuffer = new Integer[size.x][size.y];
		m_MandlebrotJob = new MandelbrotJob("", m_CanvasBuffer, size, -1.5,
				0.0, m_Zoom, m_UpdateCanvasListener);
		m_MandlebrotJob.schedule();
	}

	protected Job	m_MandlebrotJob	= null;

	protected void drawImageData(final ImageData p_ImageData)
	{
		final GC gc = new GC(m_Canvas);
		gc.drawImage(new Image(Display.getCurrent(), p_ImageData), 0, 0);
		gc.dispose();
	}

	protected Point getBufferSize()
	{
		if (m_Canvas == null)
		{
			return new Point(0, 0);
		}
		else
		{
			return m_Canvas.getSize();
		}
	}

	/**
	 * Passing the focus request to the viewer's control.
	 */
	@Override
	public void setFocus()
	{
		m_Canvas.setFocus();
	}
}